package com.ticket.order.mapper;

import com.ticket.common.mybatis.BaseMapperX;
import com.ticket.order.entity.PayOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 支付单 Mapper
 */
@Mapper
public interface PayOrderMapper extends BaseMapperX<PayOrder> {

    /**
     * 根据订单编号查询支付单
     *
     * @param orderNo 订单编号
     * @return 支付单实体
     */
    PayOrder selectByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 根据支付单号查询
     *
     * @param payOrderNo 支付单号
     * @return 支付单实体
     */
    PayOrder selectByPayOrderNo(@Param("payOrderNo") String payOrderNo);
}
