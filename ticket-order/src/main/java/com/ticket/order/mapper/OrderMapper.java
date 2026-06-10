package com.ticket.order.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ticket.common.mybatis.BaseMapperX;
import com.ticket.order.entity.Order;
import com.ticket.order.vo.OrderVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 订单 Mapper
 */
@Mapper
public interface OrderMapper extends BaseMapperX<Order> {

    /**
     * 根据订单编号查询
     *
     * @param orderNo 订单编号
     * @return 订单实体
     */
    Order selectByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 根据用户ID分页查询订单列表
     *
     * @param page   分页参数
     * @param userId 用户ID
     * @param status 订单状态（可选，null表示不筛选）
     * @return 分页订单VO列表
     */
    Page<OrderVO> selectByUserId(Page<OrderVO> page,
                                  @Param("userId") Long userId,
                                  @Param("status") Integer status);

    /**
     * 乐观状态更新（CAS方式更新订单状态）
     * <p>
     * 只有当前状态等于 fromStatus 时才会更新为 toStatus
     * 返回受影响行数，0 表示更新失败（状态已变更）
     *
     * @param orderNo    订单编号
     * @param fromStatus 原状态
     * @param toStatus   目标状态
     * @return 受影响行数
     */
    int updateStatus(@Param("orderNo") String orderNo,
                     @Param("fromStatus") int fromStatus,
                     @Param("toStatus") int toStatus);
}
