package com.ticket.common.redis;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Redis 工具类
 * <p>
 * 封装常用操作，统一 key 前缀管理
 * 使用 StringRedisTemplate 保证简单可靠
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisUtil {

    private final StringRedisTemplate redisTemplate;

    // ==================== String 操作 ====================

    /** 设置值 */
    public void set(String key, String value) {
        redisTemplate.opsForValue().set(key, value);
    }

    /** 设置值（带过期时间） */
    public void set(String key, String value, long timeout, TimeUnit unit) {
        redisTemplate.opsForValue().set(key, value, timeout, unit);
    }

    /** 获取值 */
    public String get(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    /** 获取并删除 */
    public String getAndDelete(String key) {
        return redisTemplate.opsForValue().getAndDelete(key);
    }

    /** 设置值，仅当 key 不存在时（分布式锁 / 幂等校验） */
    public boolean setNx(String key, String value, long timeout, TimeUnit unit) {
        Boolean result = redisTemplate.opsForValue().setIfAbsent(key, value, timeout, unit);
        return Boolean.TRUE.equals(result);
    }

    /** 自增 */
    public Long increment(String key, long delta) {
        return redisTemplate.opsForValue().increment(key, delta);
    }

    /** 自减 */
    public Long decrement(String key, long delta) {
        return redisTemplate.opsForValue().decrement(key, delta);
    }

    // ==================== Key 操作 ====================

    /** 判断 key 是否存在 */
    public boolean hasKey(String key) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    /** 删除 key */
    public boolean delete(String key) {
        return Boolean.TRUE.equals(redisTemplate.delete(key));
    }

    /** 批量删除 */
    public long delete(Collection<String> keys) {
        Long count = redisTemplate.delete(keys);
        return count != null ? count : 0;
    }

    /** 设置过期时间 */
    public boolean expire(String key, long timeout, TimeUnit unit) {
        return Boolean.TRUE.equals(redisTemplate.expire(key, timeout, unit));
    }

    /** 获取过期时间（秒） */
    public long getExpire(String key) {
        Long expire = redisTemplate.getExpire(key, TimeUnit.SECONDS);
        return expire != null ? expire : -1;
    }

    // ==================== Hash 操作 ====================

    /** Hash 设置单个字段 */
    public void hSet(String key, String field, String value) {
        redisTemplate.opsForHash().put(key, field, value);
    }

    /** Hash 获取单个字段 */
    public Object hGet(String key, String field) {
        return redisTemplate.opsForHash().get(key, field);
    }

    /** Hash 获取所有字段 */
    public Map<Object, Object> hGetAll(String key) {
        return redisTemplate.opsForHash().entries(key);
    }

    /** Hash 批量设置 */
    public void hSetAll(String key, Map<String, String> map) {
        redisTemplate.opsForHash().putAll(key, map);
    }

    /** Hash 删除字段 */
    public long hDelete(String key, Object... fields) {
        return redisTemplate.opsForHash().delete(key, fields);
    }

    // ==================== List 操作 ====================

    /** List 右推（入队） */
    public long lRightPush(String key, String value) {
        Long count = redisTemplate.opsForList().rightPush(key, value);
        return count != null ? count : 0;
    }

    /** List 左弹（出队） */
    public String lLeftPop(String key) {
        return redisTemplate.opsForList().leftPop(key);
    }

    /** List 范围获取 */
    public List<String> lRange(String key, long start, long end) {
        return redisTemplate.opsForList().range(key, start, end);
    }

    // ==================== Set 操作 ====================

    /** Set 添加元素 */
    public long sAdd(String key, String... values) {
        Long count = redisTemplate.opsForSet().add(key, values);
        return count != null ? count : 0;
    }

    /** Set 是否包含 */
    public boolean sIsMember(String key, String value) {
        return Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(key, value));
    }

    /** Set 获取所有成员 */
    public Set<String> sMembers(String key) {
        return redisTemplate.opsForSet().members(key);
    }

    // ==================== ZSet (Sorted Set) 操作 ====================

    /** ZSet 添加元素 */
    public boolean zAdd(String key, String value, double score) {
        return Boolean.TRUE.equals(redisTemplate.opsForZSet().add(key, value, score));
    }

    /** ZSet 按分数范围获取 */
    public Set<String> zRangeByScore(String key, double min, double max) {
        return redisTemplate.opsForZSet().rangeByScore(key, min, max);
    }

    /** ZSet 移除元素 */
    public long zRemove(String key, String... values) {
        Long count = redisTemplate.opsForZSet().remove(key, (Object[]) values);
        return count != null ? count : 0;
    }
}
