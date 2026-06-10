package com.ticket.purchase.controller;

import com.ticket.common.core.context.UserContextHolder;
import com.ticket.common.core.result.R;
import com.ticket.purchase.dto.PurchaseRequest;
import com.ticket.purchase.service.PurchaseService;
import com.ticket.purchase.vo.PurchaseResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 购票接口
 * <p>
 * ======================================================================
 * 接口设计说明
 * ======================================================================
 * <p>
 * POST /api/purchase/buy —— 购票（用户侧接口）
 * - 必须登录（UserContextHolder.requireUserId()）
 * - 前端需先获取幂等 token，再携带 token 调用此接口
 * - 返回 PurchaseResult，前端根据 status 决定后续流程：
 *   PROCESSING -> 跳转订单详情页，轮询订单状态
 *   SOLD_OUT   -> 提示售罄，引导选择其他场次
 *   FAILED     -> 提示错误信息，引导重试
 * <p>
 * POST /api/purchase/rollback —— 库存回滚（内部接口）
 * - 订单服务在以下场景调用此接口：
 *   1. 订单超时未支付（15分钟），释放锁定的票
 *   2. 用户主动取消订单
 *   3. 支付失败
 * - 内部接口，需要通过网关注入 HEADER_FROM_GATEWAY 标识
 * <p>
 * ======================================================================
 * 性能指标（设计目标）
 * ======================================================================
 * - 购票接口 P99 延迟 < 200ms
 * - 售罄返回 P99 延迟 < 50ms（Lua 脚本直接返回，无 DB 操作）
 * - 单机 QPS > 5000（Redis Lua + 异步 Kafka）
 * ======================================================================
 */
@Slf4j
@RestController
@RequestMapping("/api/purchase")
@RequiredArgsConstructor
public class PurchaseController {

    private final PurchaseService purchaseService;

    /**
     * 购票接口（高并发核心入口）
     * <p>
     * 用户点击"购票"按钮时调用此接口
     * 整个请求链路（同步部分）：
     * 1. 幂等校验（Redis SETNX）
     * 2. 限流检查（Redis 计数器）
     * 3. 分布式锁（Redisson）
     * 4. Redis Lua 扣库存（原子操作）
     * 5. DB 写入本地消息表（单次 insert）
     * 6. 异步发送 Kafka（不阻塞当前请求）
     * 7. 返回结果
     * <p>
     * 关键设计决策：
     * - 不在同步链路中查询 DB 库存（太慢），直接用 Redis Lua 判断
     * - 不在同步链路中创建订单（太慢），通过 Kafka 异步创建
     * - DB 只做一次 insert（本地消息表），保证写入性能
     *
     * @param request 购票请求（@Valid 触发参数校验）
     * @return 统一响应结果
     */
    @PostMapping("/buy")
    public R<PurchaseResult> purchase(@RequestBody @Valid PurchaseRequest request) {
        // 获取当前登录用户ID（未登录会抛 AuthException）
        Long userId = UserContextHolder.requireUserId();

        log.info("收到购票请求: userId={}, showId={}, levelId={}, qty={}",
                userId, request.getShowId(), request.getTicketLevelId(), request.getQuantity());

        // 执行购票
        PurchaseResult result = purchaseService.purchase(userId, request);

        log.info("购票结果: userId={}, orderNo={}, status={}",
                userId, result.getOrderNo(), result.getStatus());

        return R.ok(result);
    }

    /**
     * 库存回滚接口（内部服务调用）
     * <p>
     * 订单服务在以下场景调用：
     * 1. 订单超时未支付（ORDER_TIMEOUT）
     * 2. 用户取消订单（ORDER_CANCELLED）
     * 3. 支付失败（PAY_FAIL）
     * <p>
     * 回滚操作：
     * 1. 执行 Redis Lua restore_stock 脚本，将库存加回
     * 2. 回滚时设置 totalStock 上限，防止重复回滚
     * 3. 记录回滚日志，便于审计
     * <p>
     * 安全说明：
     * - 此接口只允许内部服务调用（通过网关鉴权）
     * - 外部用户无法直接访问此接口
     *
     * @param showId        节目ID
     * @param ticketLevelId 票档ID
     * @param quantity      回滚数量
     * @return 统一响应结果
     */
    @PostMapping("/rollback")
    public R<Void> rollbackStock(@RequestParam Long showId,
                                  @RequestParam Long ticketLevelId,
                                  @RequestParam Integer quantity) {
        log.info("收到库存回滚请求: showId={}, levelId={}, qty={}", showId, ticketLevelId, quantity);

        purchaseService.rollbackStock(showId, ticketLevelId, quantity);

        log.info("库存回滚完成: showId={}, levelId={}, qty={}", showId, ticketLevelId, quantity);
        return R.ok();
    }
}
