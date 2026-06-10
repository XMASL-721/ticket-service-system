package com.ticket.purchase.service;

import com.ticket.purchase.dto.PurchaseRequest;
import com.ticket.purchase.vo.PurchaseResult;

/**
 * 购票服务接口
 * <p>
 * 高并发抢票核心服务，提供购票和库存回滚两个核心能力
 * <p>
 * 购票流程（四层一致性保障）：
 * 第一层：Redis Lua 原子扣库存 —— 挡住 99% 的无效请求
 * 第二层：本地消息表 + Kafka 异步下单 —— 削峰填谷，保护 DB
 * 第三层：定时任务补偿重试 —— 保证消息最终投递成功
 * 第四层：Redis vs DB 对账 —— 兜底纠错，防止超卖或少卖
 */
public interface PurchaseService {

    /**
     * 购票（高并发核心方法）
     * <p>
     * 完整流程：
     * 1. 幂等校验（Redis SETNX 防重复提交）
     * 2. 限流检查（Redis 计数器，每用户每场次限流）
     * 3. Redis Lua 原子扣减库存
     * 4. 写入本地消息表（PurchaseMessage，status=PENDING）
     * 5. 异步发送 Kafka 消息（OrderCreateEvent）
     *    - 成功回调：更新 PurchaseMessage status=SUCCESS
     *    - 失败：记录日志，等待补偿任务重试
     * 6. 返回 PurchaseResult.processing(orderNo)
     *
     * @param userId  当前登录用户ID（从 UserContextHolder 获取）
     * @param request 购票请求参数
     * @return 购票结果（PROCESSING / SOLD_OUT / FAILED）
     */
    PurchaseResult purchase(Long userId, PurchaseRequest request);

    /**
     * 回滚库存（内部接口，订单超时/取消时调用）
     * <p>
     * 执行 Redis Lua restore_stock 脚本，将已扣减的库存加回
     * 回滚时设置 totalStock 上限，防止重复回滚
     *
     * @param showId        节目ID
     * @param ticketLevelId 票档ID
     * @param quantity      回滚数量
     */
    void rollbackStock(Long showId, Long ticketLevelId, Integer quantity);
}
