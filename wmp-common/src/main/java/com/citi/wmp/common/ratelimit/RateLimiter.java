package com.citi.wmp.common.ratelimit;

import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RRateLimiter;
import org.redisson.api.RateIntervalUnit;
import org.redisson.api.RateType;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

/**
 * 分布式限流器
 * <p>
 * 基于Redisson实现的分布式限流器，用于控制API访问频率，防止系统过载。
 * 支持多种限流模式：
 * 1. 令牌桶算法：平滑处理突发流量，允许一定程度的突发请求
 * 2. 漏桶算法：严格控制请求速率，请求速率恒定
 * 
 * @author Wealth Management Platform Team
 */
@Component
public class RateLimiter {



    private final RedissonClient redissonClient;
    
    /**
     * 限流器缓存，避免频繁创建限流器实例
     */
    private final ConcurrentHashMap<String, RRateLimiter> rateLimiterCache = new ConcurrentHashMap<>();

    @Autowired
    public RateLimiter(RedissonClient redissonClient) {
        this.redissonClient = redissonClient;
    }

    /**
     * 尝试获取令牌，基于令牌桶算法
     * <p>
     * 令牌桶算法特点：
     * - 以恒定速率向桶中放入令牌
     * - 允许一定程度的突发流量（桶满时可以一次性获取多个令牌）
     * - 当桶中令牌不足时，请求被限流
     *
     * @param key       限流器标识，通常使用业务名称或接口名称
     * @param rate      令牌生成速率
     * @param interval  令牌生成时间间隔
     * @param unit      时间单位
     * @param permits   请求需要的令牌数量，默认为1
     * @return 是否获取到令牌
     */
    public boolean tryAcquire(String key, long rate, long interval, RateIntervalUnit unit, long permits) {
        RRateLimiter rateLimiter = getRateLimiter(key, RateType.OVERALL, rate, interval, unit);
        boolean acquired = rateLimiter.tryAcquire(permits);
        if (!acquired) {
            System.out.println(String.format("限流器[%s]拒绝请求，速率超过%d个请求/%d%s", key, rate, interval, unit.name().toLowerCase()));
        }
        return acquired;
    }

    /**
     * 尝试获取令牌，基于令牌桶算法（默认获取1个令牌）
     *
     * @param key       限流器标识
     * @param rate      令牌生成速率
     * @param interval  令牌生成时间间隔
     * @param unit      时间单位
     * @return 是否获取到令牌
     */
    public boolean tryAcquire(String key, long rate, long interval, RateIntervalUnit unit) {
        return tryAcquire(key, rate, interval, unit, 1);
    }

    /**
     * 尝试获取令牌，基于漏桶算法
     * <p>
     * 漏桶算法特点：
     * - 请求速率恒定，不允许突发流量
     * - 当请求速率超过漏桶速率时，请求被限流
     *
     * @param key       限流器标识
     * @param rate      漏桶速率
     * @param interval  漏桶时间间隔
     * @param unit      时间单位
     * @param permits   请求需要的令牌数量，默认为1
     * @return 是否获取到令牌
     */
    public boolean tryAcquireWithLeakyBucket(String key, long rate, long interval, RateIntervalUnit unit, long permits) {
        RRateLimiter rateLimiter = getRateLimiter(key, RateType.PER_CLIENT, rate, interval, unit);
        boolean acquired = rateLimiter.tryAcquire(permits);
        if (!acquired) {
            System.out.println(String.format("漏桶限流器[%s]拒绝请求，速率超过%d个请求/%d%s", key, rate, interval, unit.name().toLowerCase()));
        }
        return acquired;
    }

    /**
     * 尝试获取令牌，基于漏桶算法（默认获取1个令牌）
     *
     * @param key       限流器标识
     * @param rate      漏桶速率
     * @param interval  漏桶时间间隔
     * @param unit      时间单位
     * @return 是否获取到令牌
     */
    public boolean tryAcquireWithLeakyBucket(String key, long rate, long interval, RateIntervalUnit unit) {
        return tryAcquireWithLeakyBucket(key, rate, interval, unit, 1);
    }

    /**
     * 获取限流器实例，如果不存在则创建
     *
     * @param key       限流器标识
     * @param rateType  限流类型
     * @param rate      速率
     * @param interval  时间间隔
     * @param unit      时间单位
     * @return 限流器实例
     */
    private RRateLimiter getRateLimiter(String key, RateType rateType, long rate, long interval, RateIntervalUnit unit) {
        String cacheKey = String.format("%s:%s:%d:%d:%s", key, rateType, rate, interval, unit);
        return rateLimiterCache.computeIfAbsent(cacheKey, k -> {
            RRateLimiter rateLimiter = redissonClient.getRateLimiter("wmp:rate-limiter:" + key);
            boolean initialized = rateLimiter.trySetRate(rateType, rate, interval, unit);
            if (initialized) {
                System.out.println(String.format("初始化限流器[%s]成功，类型=%s，速率=%d个请求/%d%s", 
                        key, rateType, rate, interval, unit.name().toLowerCase()));
            }
            return rateLimiter;
        });
    }

    /**
     * 删除限流器
     *
     * @param key 限流器标识
     */
    public void remove(String key) {
        rateLimiterCache.entrySet().removeIf(entry -> entry.getKey().startsWith(key + ":"));
        redissonClient.getRateLimiter("wmp:rate-limiter:" + key).delete();
        System.out.println(String.format("删除限流器[%s]成功", key));
    }
}