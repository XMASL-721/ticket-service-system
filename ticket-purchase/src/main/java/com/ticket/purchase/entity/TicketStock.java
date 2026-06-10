package com.ticket.purchase.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.ticket.common.core.entity.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 票务库存实体
 * <p>
 * 每个节目 + 场次 + 票档 的组合对应一条库存记录
 * <p>
 * 设计说明：
 * 1. remainingStock 是 DB 层的真实库存，Redis 是缓存层的库存
 *    两者通过定时对账保持一致
 * 2. lockedStock 记录已锁定但未支付的票数（订单超时未付时释放）
 * 3. version 字段用于乐观锁，防止并发更新时丢失数据
 * <p>
 * 高并发下不直接依赖此表的行锁扣库存（太慢），
 * 而是用 Redis Lua 脚本在内存中扣减，DB 只做最终一致校验
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("ticket_stock")
public class TicketStock extends BaseEntity {

    /** 节目ID */
    private Long showId;

    /** 场次ID */
    private Long sessionId;

    /** 票档ID（如：VIP/一等座/二等座） */
    private Long ticketLevelId;

    /** 总库存量（开售时的初始值，不做变更，用于校验和回滚上限） */
    private Integer totalStock;

    /**
     * 剩余可用库存（DB层真实值）
     * <p>
     * 与 Redis 库存可能存在短暂不一致，定时对账任务负责纠错
     * 扣减时使用乐观锁（version）保护
     */
    private Integer remainingStock;

    /**
     * 已锁定库存（订单创建但尚未支付）
     * <p>
     * 订单支付成功 -> lockedStock -= quantity, remainingStock -= quantity
     * 订单超时取消 -> lockedStock -= quantity, remainingStock += quantity（回滚）
     */
    private Integer lockedStock;

    /**
     * 乐观锁版本号
     * <p>
     * MyBatis-Plus @Version 自动处理：
     * UPDATE ticket_stock SET remaining_stock = #{val}, version = version + 1
     * WHERE id = #{id} AND version = #{version}
     */
    @Version
    private Integer version;
}
