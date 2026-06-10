package com.ticket.common.redis;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 分布式锁工具类（基于 Redisson）
 * <p>
 * 使用 Redisson 的 RLock 实现，底层是 Redis Lua 脚本，安全且高效
 * <p>
 * 使用示例：
 * <pre>
 * // 方式一：函数式（推荐，自动释放锁）
 * Order order = distributedLock.executeWithLock(
 *     "order:create:" + userId,
 *     5, 30, TimeUnit.SECONDS,
 *     () -> orderService.createOrder(request)
 * );
 *
 * // 方式二：手动加锁/释放
 * String lockKey = "lock:purchase:" + showId;
 * if (distributedLock.tryLock(lockKey, 3, 30, TimeUnit.SECONDS)) {
 *     try {
 *         // 业务逻辑
 *     } finally {
 *         distributedLock.unlock(lockKey);
 *     }
 * }
 * </pre>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DistributedLock {

    private final RedissonClient redissonClient;

    /**
     * 加锁并执行业务逻辑（推荐方式）
     *
     * @param lockKey    锁的key
     * @param waitTime   等待获取锁的最大时间
     * @param leaseTime  锁的自动释放时间
     * @param unit       时间单位
     * @param supplier   业务逻辑
     * @return 业务逻辑返回值
     */
    public <T> T executeWithLock(String lockKey, long waitTime, long leaseTime,
                                  TimeUnit unit, Supplier<T> supplier) {
        RLock lock = redissonClient.getLock(lockKey);
        boolean acquired = false;
        try {
            acquired = lock.tryLock(waitTime, leaseTime, unit);
            if (!acquired) {
                log.warn("获取分布式锁失败: key={}", lockKey);
                throw new com.ticket.common.core.exception.BusinessException(
                        com.ticket.common.core.enums.ErrorCode.PURCHASE_BUSY);
            }
            return supplier.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new com.ticket.common.core.exception.BusinessException(
                    com.ticket.common.core.enums.ErrorCode.SYSTEM_ERROR, "获取锁被中断");
        } finally {
            if (acquired && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 加锁并执行（无返回值版本）
     */
    public void executeWithLock(String lockKey, long waitTime, long leaseTime,
                                 TimeUnit unit, Runnable runnable) {
        executeWithLock(lockKey, waitTime, leaseTime, unit, () -> {
            runnable.run();
            return null;
        });
    }

    /**
     * 尝试获取锁（不自动释放，需要手动 unlock）
     */
    public boolean tryLock(String lockKey, long waitTime, long leaseTime, TimeUnit unit) {
        try {
            RLock lock = redissonClient.getLock(lockKey);
            return lock.tryLock(waitTime, leaseTime, unit);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * 释放锁（仅释放当前线程持有的锁）
     */
    public void unlock(String lockKey) {
        RLock lock = redissonClient.getLock(lockKey);
        if (lock.isHeldByCurrentThread()) {
            lock.unlock();
        }
    }
}
