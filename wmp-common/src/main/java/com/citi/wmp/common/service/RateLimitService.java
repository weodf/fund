package com.citi.wmp.common.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

/**
 * 限流服务
 * 基于Redis实现的分布式限流
 */
@Service
@RequiredArgsConstructor
public class RateLimitService {

    private final RedisTemplate<String, Object> redisTemplate;

    private static final String RATE_LIMIT_KEY_PREFIX = "rate_limit:";
    private static final String TRADE_LIMIT_KEY_PREFIX = "trade_limit:";

    /**
     * Redis Lua脚本实现令牌桶算法
     */
    private static final String RATE_LIMIT_SCRIPT =
            "local key = KEYS[1]\n" +
            "local capacity = tonumber(ARGV[1])\n" +
            "local rate = tonumber(ARGV[2])\n" +
            "local now = tonumber(ARGV[3])\n" +
            "local requested = tonumber(ARGV[4])\n" +
            "\n" +
            "local fill_time = capacity/rate\n" +
            "local ttl = math.floor(fill_time*2)\n" +
            "\n" +
            "local last_tokens = tonumber(redis.call('get', key))\n" +
            "if last_tokens == nil then\n" +
            "    last_tokens = capacity\n" +
            "end\n" +
            "\n" +
            "local last_refreshed = tonumber(redis.call('get', key..'_ts'))\n" +
            "if last_refreshed == nil then\n" +
            "    last_refreshed = 0\n" +
            "end\n" +
            "\n" +
            "local delta = math.max(0, now-last_refreshed)\n" +
            "local filled_tokens = math.min(capacity, last_tokens+(delta*rate))\n" +
            "\n" +
            "local allowed = filled_tokens >= requested\n" +
            "local new_tokens = filled_tokens\n" +
            "if allowed then\n" +
            "    new_tokens = filled_tokens - requested\n" +
            "end\n" +
            "\n" +
            "redis.call('setex', key, ttl, new_tokens)\n" +
            "redis.call('setex', key..'_ts', ttl, now)\n" +
            "\n" +
            "return allowed";

    private final RedisScript<Boolean> rateLimitScript = new DefaultRedisScript<>(
            RATE_LIMIT_SCRIPT, Boolean.class);

    /**
     * 检查API限流
     *
     * @param key 限流键
     * @param capacity 令牌桶容量
     * @param rate 令牌生成速率（个/秒）
     * @param requested 请求令牌数
     * @return 是否允许请求
     */
    public boolean checkRateLimit(String key, int capacity, double rate, int requested) {
        String redisKey = RATE_LIMIT_KEY_PREFIX + key;
        long now = System.currentTimeMillis() / 1000;

        try {
            Boolean allowed = redisTemplate.execute(rateLimitScript,
                    Collections.singletonList(redisKey),
                    capacity, rate, now, requested);
            return Boolean.TRUE.equals(allowed);
        } catch (Exception e) {
            System.out.println(String.format("Failed to check rate limit for key: %s, error: %s", key, e.getMessage()));
            return true; // 降级策略：限流失败时允许请求
        }
    }

    /**
     * 检查交易限额
     *
     * @param accountId 账户ID
     * @param amount 交易金额
     * @param limit 限额
     * @param duration 统计周期
     * @return 是否允许交易
     */
    public boolean checkTradeLimit(String accountId, double amount, double limit, Duration duration) {
        String redisKey = TRADE_LIMIT_KEY_PREFIX + accountId;

        try {
            // 获取当前累计金额
            Double current = (Double) redisTemplate.opsForValue().get(redisKey);
            if (current == null) {
                current = 0.0;
            }

            // 检查是否超过限额
            if (current + amount > limit) {
                return false;
            }

            // 更新累计金额
            redisTemplate.opsForValue().set(redisKey, current + amount,
                    duration.getSeconds(), TimeUnit.SECONDS);
            return true;
        } catch (Exception e) {
            System.out.println(String.format("Failed to check trade limit for account: %s, error: %s", accountId, e.getMessage()));
            return false; // 降级策略：限流失败时拒绝请求
        }
    }

    /**
     * 检查交易频率限制
     *
     * @param accountId 账户ID
     * @param maxCount 最大交易次数
     * @param duration 统计周期
     * @return 是否允许交易
     */
    public boolean checkTradeFrequency(String accountId, int maxCount, Duration duration) {
        String redisKey = TRADE_LIMIT_KEY_PREFIX + accountId + ":freq";

        try {
            // 获取当前交易次数
            Long count = redisTemplate.opsForValue().increment(redisKey);
            if (count == null || count == 1) {
                redisTemplate.expire(redisKey, duration.getSeconds(), TimeUnit.SECONDS);
            }

            return count <= maxCount;
        } catch (Exception e) {
            System.out.println(String.format("Failed to check trade frequency for account: %s, error: %s", accountId, e.getMessage()));
            return false; // 降级策略：限流失败时拒绝请求
        }
    }

    /**
     * 重置交易限额
     *
     * @param accountId 账户ID
     */
    public void resetTradeLimit(String accountId) {
        String redisKey = TRADE_LIMIT_KEY_PREFIX + accountId;
        try {
            redisTemplate.delete(redisKey);
        } catch (Exception e) {
            System.out.println(String.format("Failed to reset trade limit for account: %s, error: %s", accountId, e.getMessage()));
        }
    }
}