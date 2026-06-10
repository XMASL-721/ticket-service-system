package com.ticket.order.service;

import com.ticket.common.core.page.PageQuery;
import com.ticket.common.core.page.PageResult;
import com.ticket.order.dto.CreateOrderDTO;
import com.ticket.order.vo.OrderDetailVO;
import com.ticket.order.vo.OrderVO;

/**
 * 订单服务接口
 */
public interface OrderService {

    /**
     * 创建订单
     * <p>
     * 生成订单编号，设置15分钟超时，插入订单+订单明细，
     * 发送 Kafka 消息到 ticket-order-create 主题
     *
     * @param dto 创建订单参数
     * @return 订单编号
     */
    String createOrder(CreateOrderDTO dto);

    /**
     * 查询订单详情（含票明细）
     *
     * @param orderNo 订单编号
     * @return 订单详情VO
     */
    OrderDetailVO getOrderDetail(String orderNo);

    /**
     * 查询用户订单列表（分页）
     *
     * @param userId    用户ID
     * @param status    订单状态（可选）
     * @param pageQuery 分页参数
     * @return 分页订单列表
     */
    PageResult<OrderVO> getUserOrders(Long userId, Integer status, PageQuery pageQuery);

    /**
     * 取消订单
     * <p>
     * 校验订单归属当前用户，状态从 待支付->已取消，发送 Kafka 取消消息
     *
     * @param orderNo 订单编号
     */
    void cancelOrder(String orderNo);

    /**
     * 超时关闭订单
     * <p>
     * 状态从 待支付->超时关闭（由定时任务或延迟队列触发）
     *
     * @param orderNo 订单编号
     */
    void timeoutOrder(String orderNo);
}
