package com.ticket.order.mapper;

import com.ticket.common.mybatis.BaseMapperX;
import com.ticket.order.entity.OrderDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单明细 Mapper
 */
@Mapper
public interface OrderDetailMapper extends BaseMapperX<OrderDetail> {

    /**
     * 根据订单ID查询明细列表
     *
     * @param orderId 订单ID
     * @return 明细列表
     */
    List<OrderDetail> selectByOrderId(@Param("orderId") Long orderId);

    /**
     * 根据订单编号查询明细列表
     *
     * @param orderNo 订单编号
     * @return 明细列表
     */
    List<OrderDetail> selectByOrderNo(@Param("orderNo") String orderNo);
}
