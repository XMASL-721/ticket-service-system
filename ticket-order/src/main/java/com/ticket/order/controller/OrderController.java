package com.ticket.order.controller;

import com.ticket.common.core.context.UserContextHolder;
import com.ticket.common.core.page.PageQuery;
import com.ticket.common.core.page.PageResult;
import com.ticket.common.core.result.R;
import com.ticket.order.dto.CreateOrderDTO;
import com.ticket.order.service.OrderService;
import com.ticket.order.vo.OrderDetailVO;
import com.ticket.order.vo.OrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 订单控制器
 */
@Slf4j
@Api(tags = "订单服务")
@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * 创建订单
     */
    @ApiOperation("创建订单")
    @PostMapping("/create")
    public R<String> createOrder(@Valid @RequestBody CreateOrderDTO dto) {
        String orderNo = orderService.createOrder(dto);
        return R.ok(orderNo);
    }

    /**
     * 查询订单详情
     */
    @ApiOperation("查询订单详情")
    @GetMapping("/{orderNo}")
    public R<OrderDetailVO> getOrderDetail(@PathVariable("orderNo") String orderNo) {
        OrderDetailVO detail = orderService.getOrderDetail(orderNo);
        return R.ok(detail);
    }

    /**
     * 查询当前用户订单列表（分页）
     */
    @ApiOperation("查询用户订单列表")
    @GetMapping("/list")
    public R<PageResult<OrderVO>> getUserOrders(
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        Long userId = UserContextHolder.requireUserId();
        PageQuery pageQuery = new PageQuery();
        pageQuery.setPageNum(pageNum);
        pageQuery.setPageSize(pageSize);
        PageResult<OrderVO> result = orderService.getUserOrders(userId, status, pageQuery);
        return R.ok(result);
    }

    /**
     * 取消订单
     */
    @ApiOperation("取消订单")
    @PostMapping("/{orderNo}/cancel")
    public R<Void> cancelOrder(@PathVariable("orderNo") String orderNo) {
        orderService.cancelOrder(orderNo);
        return R.ok();
    }
}
