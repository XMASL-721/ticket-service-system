-- ============================================================
-- 库存回滚 Lua 脚本（原子操作）
-- ============================================================
-- KEYS[1] = 库存 key（格式：ticket:stock:{showId}:{ticketLevelId}）
-- ARGV[1] = 回滚数量（正整数，加回库存的数量）
-- ARGV[2] = 总库存上限（totalStock，防止回滚后库存超过初始值）
--
-- 返回值：
--   回滚后的当前库存值
--
-- 设计说明：
-- 1. 回滚时必须设置上限（maxStock），防止重复回滚导致库存虚高
--    例如：totalStock=100，当前库存=50，回滚数量=60
--    如果不设上限：50+60=110 > 100，会导致多卖
--    设置上限后：min(50+60, 100) = 100，安全
-- 2. 此脚本在以下场景调用：
--    a. Kafka 消息发送失败，补偿回滚
--    b. 订单超时未支付，释放锁定的票
--    c. 对账任务发现 Redis 库存偏低，修正
-- 3. 原子性保证：INCRBY + 上限检查在同一脚本内完成
--    避免先 GET 判断再 INCRBY 之间的并发问题
-- ============================================================

local current = tonumber(redis.call('GET', KEYS[1]))
local restore = tonumber(ARGV[1])
local maxStock = tonumber(ARGV[2])

-- key 不存在时，直接设置为 maxStock（兜底保护）
if current == nil then
    redis.call('SET', KEYS[1], maxStock)
    return maxStock
end

-- 回滚后不能超过总库存上限
if current + restore > maxStock then
    redis.call('SET', KEYS[1], maxStock)
    return maxStock
else
    redis.call('INCRBY', KEYS[1], restore)
    return current + restore
end
