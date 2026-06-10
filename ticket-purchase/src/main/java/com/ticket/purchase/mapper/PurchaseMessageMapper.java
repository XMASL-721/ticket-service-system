package com.ticket.purchase.mapper;

import com.ticket.common.mybatis.BaseMapperX;
import com.ticket.purchase.entity.PurchaseMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 本地消息表 Mapper
 * <p>
 * 负责本地消息的 CRUD，是购票服务数据一致性的核心组件
 * <p>
 * 关键查询：
 * - selectPendingMessages：定时补偿任务扫描待重试消息
 * - countPendingByShow：对账任务检查是否有在途消息
 */
@Mapper
public interface PurchaseMessageMapper extends BaseMapperX<PurchaseMessage> {

    /**
     * 查询待重试的消息列表
     * <p>
     * 查询条件：
     * 1. msg_status = 'PENDING'（只处理待发送的消息）
     * 2. next_retry_time < #{now}（已到重试时间，指数退避控制）
     * 3. retry_count < max_retry（未超过最大重试次数）
     * 4. deleted = 0（未被逻辑删除）
     * <p>
     * 按 next_retry_time ASC 排序，优先处理最早需要重试的消息
     * 限制每次处理数量（limit），避免单次处理过多导致任务超时
     *
     * @param now   当前时间
     * @param limit 单次最大处理条数（建议 100）
     * @return 待重试消息列表
     */
    List<PurchaseMessage> selectPendingMessages(@Param("now") LocalDateTime now,
                                                 @Param("limit") int limit);

    /**
     * 统计指定节目 + 票档下 PENDING 状态的消息总数量
     * <p>
     * 对账任务使用：如果存在 PENDING 消息，说明有"在途"的扣减操作，
     * 此时 Redis 库存少于 DB 库存是正常的，不应触发对账修复
     *
     * @param showId        节目ID
     * @param ticketLevelId 票档ID
     * @return PENDING 消息数量
     */
    int countPendingByShow(@Param("showId") Long showId,
                           @Param("ticketLevelId") Long ticketLevelId);

    /**
     * 更新消息状态
     * <p>
     * Kafka 发送成功后将状态从 PENDING 改为 SUCCESS
     * 超过最大重试次数后将状态改为 FAILED
     *
     * @param id     消息记录ID
     * @param status 新状态（SUCCESS / FAILED）
     * @return 受影响行数
     */
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    /**
     * 更新重试信息（指数退避）
     * <p>
     * 每次重试失败后调用：
     * - retry_count + 1
     * - next_retry_time = now + (30s * 2^retryCount)
     *
     * @param id            消息记录ID
     * @param retryCount    新的重试次数
     * @param nextRetryTime 下次重试时间
     * @return 受影响行数
     */
    int updateRetryInfo(@Param("id") Long id,
                        @Param("retryCount") int retryCount,
                        @Param("nextRetryTime") LocalDateTime nextRetryTime);
}
