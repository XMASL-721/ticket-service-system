package com.ticket.order.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ticket.common.core.enums.ErrorCode;
import com.ticket.common.core.exception.BusinessException;
import com.ticket.common.core.page.PageQuery;
import com.ticket.common.core.page.PageResult;
import com.ticket.common.kafka.KafkaProducerHelper;
import com.ticket.order.dto.CreateOrderDTO;
import com.ticket.order.entity.Order;
import com.ticket.order.entity.OrderDetail;
import com.ticket.order.enums.OrderStatus;
import com.ticket.order.mapper.OrderDetailMapper;
import com.ticket.order.mapper.OrderMapper;
import com.ticket.order.service.OrderService;
import com.ticket.order.vo.OrderDetailVO;
import com.ticket.order.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import cn.hutool.core.util.IdUtil;

import static com.ticket.common.core.constant.Constants.*;

/**
 * 订单服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderDetailMapper orderDetailMapper;
    private final KafkaProducerHelper kafkaProducerHelper;

    /**
     * 创建订单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createOrder(CreateOrderDTO dto) {
        log.info("创建订单, userId={}, showId={}, sessionId={}, ticketLevelId={}, quantity={}",
                dto.getUserId(), dto.getShowId(), dto.getSessionId(), dto.getTicketLevelId(), dto.getQuantity());

        // 1. 生成订单编号（雪花算法）
        String orderNo = IdUtil.getSnowflakeNextIdStr();

        // 2. 构建订单实体
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(dto.getUserId());
        order.setShowId(dto.getShowId());
        order.setSessionId(dto.getSessionId());
        order.setTicketLevelId(dto.getTicketLevelId());
        order.setQuantity(dto.getQuantity());
        // 单价和总金额在实际场景中应从票档信息获取，此处做占位处理
        order.setUnitPrice(BigDecimal.ZERO);
        order.setTotalAmount(BigDecimal.ZERO);
        order.setStatus(OrderStatus.PENDING.getCode());
        // 设置15分钟超时
        order.setExpireTime(LocalDateTime.now().plusMinutes(ORDER_TIMEOUT_MINUTES));

        orderMapper.insert(order);
        log.info("订单创建成功, orderNo={}", orderNo);

        // 3. 创建订单明细（占位，实际场景中应根据座位信息生成多条明细）
        OrderDetail detail = new OrderDetail();
        detail.setOrderId(order.getId());
        detail.setOrderNo(orderNo);
        detail.setSeatInfo("");
        detail.setTicketCode(IdUtil.getSnowflakeNextIdStr());
        detail.setStatus(OrderStatus.PENDING.getCode());
        orderDetailMapper.insert(detail);

        // 4. 发送 Kafka 消息（订单创建事件）
        Map<String, Object> message = new HashMap<>(8);
        message.put("orderNo", orderNo);
        message.put("userId", dto.getUserId());
        message.put("showId", dto.getShowId());
        message.put("sessionId", dto.getSessionId());
        message.put("ticketLevelId", dto.getTicketLevelId());
        message.put("quantity", dto.getQuantity());
        message.put("expireTime", order.getExpireTime().toString());
        kafkaProducerHelper.send(TOPIC_ORDER_CREATE, orderNo, message);
        log.info("订单创建Kafka消息已发送, orderNo={}, topic={}", orderNo, TOPIC_ORDER_CREATE);

        return orderNo;
    }

    /**
     * 查询订单详情（含票明细）
     */
    @Override
    public OrderDetailVO getOrderDetail(String orderNo) {
        log.info("查询订单详情, orderNo={}", orderNo);

        // 1. 查询订单
        Order order = orderMapper.selectByOrderNo(orderNo);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }

        // 2. 查询订单明细
        List<OrderDetail> details = orderDetailMapper.selectByOrderNo(orderNo);

        // 3. 构建返回VO
        OrderDetailVO vo = new OrderDetailVO();
        vo.setOrderNo(order.getOrderNo());
        vo.setQuantity(order.getQuantity());
        vo.setUnitPrice(order.getUnitPrice());
        vo.setTotalAmount(order.getTotalAmount());
        vo.setStatus(order.getStatus());
        // 设置状态描述
        OrderStatus orderStatus = OrderStatus.fromCode(order.getStatus());
        vo.setStatusDesc(orderStatus != null ? orderStatus.getDesc() : "未知状态");
        vo.setPayTime(order.getPayTime());
        vo.setExpireTime(order.getExpireTime());
        vo.setCreateTime(order.getCreateTime());

        // 4. 填充票明细
        if (CollUtil.isNotEmpty(details)) {
            List<OrderDetailVO.TicketInfo> tickets = details.stream().map(detail -> {
                OrderDetailVO.TicketInfo ticketInfo = new OrderDetailVO.TicketInfo();
                ticketInfo.setSeatInfo(detail.getSeatInfo());
                ticketInfo.setTicketCode(detail.getTicketCode());
                return ticketInfo;
            }).collect(Collectors.toList());
            vo.setTickets(tickets);
        } else {
            vo.setTickets(Collections.emptyList());
        }

        return vo;
    }

    /**
     * 查询用户订单列表（分页）
     */
    @Override
    public PageResult<OrderVO> getUserOrders(Long userId, Integer status, PageQuery pageQuery) {
        log.info("查询用户订单列表, userId={}, status={}, pageNum={}, pageSize={}",
                userId, status, pageQuery.getPageNum(), pageQuery.getPageSize());

        Page<OrderVO> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        Page<OrderVO> result = orderMapper.selectByUserId(page, userId, status);

        // 填充状态描述
        result.getRecords().forEach(vo -> {
            OrderStatus orderStatus = OrderStatus.fromCode(vo.getStatus());
            vo.setStatusDesc(orderStatus != null ? orderStatus.getDesc() : "未知状态");
        });

        return PageResult.of(result);
    }

    /**
     * 取消订单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(String orderNo) {
        log.info("取消订单, orderNo={}", orderNo);

        // 1. 查询订单
        Order order = orderMapper.selectByOrderNo(orderNo);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }

        // 2. 校验订单归属当前用户
        Long currentUserId = com.ticket.common.core.context.UserContextHolder.requireUserId();
        if (!order.getUserId().equals(currentUserId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权操作此订单");
        }

        // 3. 乐观状态更新：待支付 -> 已取消
        int affected = orderMapper.updateStatus(orderNo, OrderStatus.PENDING.getCode(), OrderStatus.CANCELLED.getCode());
        if (affected == 0) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR, "订单状态已变更，无法取消");
        }
        log.info("订单取消成功, orderNo={}", orderNo);

        // 4. 发送 Kafka 取消消息
        Map<String, Object> message = new HashMap<>(4);
        message.put("orderNo", orderNo);
        message.put("userId", order.getUserId());
        message.put("showId", order.getShowId());
        message.put("ticketLevelId", order.getTicketLevelId());
        message.put("quantity", order.getQuantity());
        kafkaProducerHelper.send(TOPIC_ORDER_CANCEL, orderNo, message);
        log.info("订单取消Kafka消息已发送, orderNo={}, topic={}", orderNo, TOPIC_ORDER_CANCEL);
    }

    /**
     * 超时关闭订单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void timeoutOrder(String orderNo) {
        log.info("超时关闭订单, orderNo={}", orderNo);

        // 乐观状态更新：待支付 -> 超时关闭
        int affected = orderMapper.updateStatus(orderNo, OrderStatus.PENDING.getCode(), OrderStatus.TIMEOUT.getCode());
        if (affected == 0) {
            log.warn("订单超时关闭失败（状态已变更或不存在）, orderNo={}", orderNo);
            return;
        }
        log.info("订单超时关闭成功, orderNo={}", orderNo);

        // 发送 Kafka 取消消息（超时关闭也需要释放库存）
        Order order = orderMapper.selectByOrderNo(orderNo);
        if (order != null) {
            Map<String, Object> message = new HashMap<>(4);
            message.put("orderNo", orderNo);
            message.put("userId", order.getUserId());
            message.put("showId", order.getShowId());
            message.put("ticketLevelId", order.getTicketLevelId());
            message.put("quantity", order.getQuantity());
            message.put("reason", "TIMEOUT");
            kafkaProducerHelper.send(TOPIC_ORDER_CANCEL, orderNo, message);
            log.info("订单超时Kafka消息已发送, orderNo={}, topic={}", orderNo, TOPIC_ORDER_CANCEL);
        }
    }
}
