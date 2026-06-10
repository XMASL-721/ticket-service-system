package com.ticket.purchase.mapper;

import com.ticket.common.mybatis.BaseMapperX;
import com.ticket.purchase.entity.TicketStock;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 票务库存 Mapper
 * <p>
 * 继承 BaseMapperX 获得基础 CRUD + 分页能力
 * 自定义 SQL 写在对应的 XML 文件中
 */
@Mapper
public interface TicketStockMapper extends BaseMapperX<TicketStock> {

    /**
     * 根据节目ID + 票档ID 查询库存记录
     * <p>
     * 使用场景：
     * - 购票前校验库存是否存在
     * - 对账任务获取 DB 真实库存与 Redis 比对
     *
     * @param showId        节目ID
     * @param ticketLevelId 票档ID
     * @return 库存记录（不存在时返回null）
     */
    TicketStock selectByShowAndLevel(@Param("showId") Long showId,
                                     @Param("ticketLevelId") Long ticketLevelId);

    /**
     * 查询剩余可用库存数量（仅返回 remainingStock 字段，轻量查询）
     * <p>
     * 用于对账任务比对 Redis 与 DB 的库存差异
     *
     * @param showId        节目ID
     * @param ticketLevelId 票档ID
     * @return 剩余库存数量（不存在时返回null）
     */
    Integer selectRemainingStock(@Param("showId") Long showId,
                                 @Param("ticketLevelId") Long ticketLevelId);

    /**
     * 乐观锁扣减库存（DB层兜底，对账任务使用）
     * <p>
     * 只在 version 匹配时才更新，否则返回受影响行数 0
     * 购票主流程走 Redis Lua，此方法仅用于：
     * 1. 初始化库存时写入
     * 2. 对账后修正 DB 库存
     *
     * @param id       库存记录ID
     * @param quantity 扣减数量
     * @param version  当前版本号
     * @return 受影响行数（0=乐观锁冲突）
     */
    int deductStockWithVersion(@Param("id") Long id,
                               @Param("quantity") Integer quantity,
                               @Param("version") Integer version);

    /**
     * 回滚库存（增加剩余库存，减少锁定库存）
     * <p>
     * 订单超时/取消时调用，释放已锁定的票回可售池
     *
     * @param id       库存记录ID
     * @param quantity 回滚数量
     * @return 受影响行数
     */
    int restoreStock(@Param("id") Long id, @Param("quantity") Integer quantity);

    /**
     * 锁定库存（剩余库存减少，锁定库存增加）
     * <p>
     * 订单创建成功后调用，将票从可售状态转为锁定状态
     *
     * @param id       库存记录ID
     * @param quantity 锁定数量
     * @return 受影响行数
     */
    int lockStock(@Param("id") Long id, @Param("quantity") Integer quantity);
}
