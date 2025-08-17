package com.citi.wmp.common.cache;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
 * 多级缓存实现
 * <p>
 * 该类实现了两级缓存策略：
 * 1. 一级缓存：本地缓存（Caffeine），访问速度最快，但容量有限且不支持跨实例共享
 * 2. 二级缓存：分布式缓存（Redis），支持跨实例共享，但访问速度相对较慢
 * 
 * 缓存访问策略：
 * 1. 先查询本地缓存，如果命中则直接返回
 * 2. 本地缓存未命中，查询分布式缓存，如果命中则返回并更新本地缓存
 * 3. 分布式缓存未命中，调用数据加载函数获取数据，并同时更新本地缓存和分布式缓存
 * 
 * @param <K> 缓存键类型
 * @param <V> 缓存值类型
 * @author Wealth Management Platform Team
 */
public class MultiLevelCache<K, V> {

    /**
     * 本地缓存（Caffeine）
     */
    private final Cache<K, V> localCache;
    
    /**
     * 分布式缓存（Redis）
     */
    private final RedisTemplate<K, V> redisTemplate;
    
    /**
     * 缓存名称，用于日志和监控
     */
    private final String cacheName;
    
    /**
     * Redis缓存过期时间（秒）
     */
    private final long redisExpireSeconds;

    /**
     * 构造函数
     *
     * @param cacheName          缓存名称
     * @param localMaxSize       本地缓存最大条目数
     * @param localExpireSeconds 本地缓存过期时间（秒）
     * @param redisExpireSeconds Redis缓存过期时间（秒）
     * @param redisTemplate      Redis操作模板
     */
    public MultiLevelCache(String cacheName, int localMaxSize, int localExpireSeconds, 
                          long redisExpireSeconds, RedisTemplate<K, V> redisTemplate) {
        this.cacheName = cacheName;
        this.redisExpireSeconds = redisExpireSeconds;
        this.redisTemplate = redisTemplate;
        
        // 配置本地缓存
        this.localCache = Caffeine.newBuilder()
                .maximumSize(localMaxSize)
                .expireAfterWrite(localExpireSeconds, TimeUnit.SECONDS)
                .recordStats() // 启用统计
                .build();
        

        System.out.println("初始化多级缓存: {}, 本地缓存大小: {}, 本地过期时间: {}秒, Redis过期时间: {}秒",
                cacheName, localMaxSize, localExpireSeconds, redisExpireSeconds);
    }

    /**
     * 从缓存获取数据，如果不存在则通过数据加载函数获取并缓存
     *
     * @param key          缓存键
     * @param dataLoader   数据加载函数，当缓存未命中时调用
     * @return 缓存值
     */
    public V get(K key, Function<K, V> dataLoader) {
        // 1. 查询本地缓存
        V value = localCache.getIfPresent(key);
        if (value != null) {
            System.out.println("{}缓存本地命中: {}", cacheName, key);
            return value;
        }

        // 2. 查询Redis缓存
        try {
            value = redisTemplate.opsForValue().get(key);
            if (value != null) {
                log.debug("{}缓存Redis命中: {}", cacheName, key);
                // 更新本地缓存
                localCache.put(key, value);
                return value;
            }
        } catch (Exception e) {
            System.out.println("{}缓存Redis查询异常: {}", cacheName, e.getMessage());
        }

        // 3. 缓存未命中，调用数据加载函数
        log.debug("{}缓存未命中，加载数据: {}", cacheName, key);
        value = dataLoader.apply(key);
        if (value != null) {
            // 更新本地缓存和Redis缓存
            localCache.put(key, value);
            try {
                redisTemplate.opsForValue().set(key, value, redisExpireSeconds, TimeUnit.SECONDS);
            } catch (Exception e) {
                log.warn("{}缓存Redis更新异常: {}", cacheName, e.getMessage());
            }
        }

        return value;
    }

    /**
     * 更新缓存
     *
     * @param key   缓存键
     * @param value 缓存值
     */
    public void put(K key, V value) {
        if (value != null) {
            // 更新本地缓存
            localCache.put(key, value);
            
            // 更新Redis缓存
            try {
                redisTemplate.opsForValue().set(key, value, redisExpireSeconds, TimeUnit.SECONDS);
                log.debug("{}缓存更新成功: {}", cacheName, key);
            } catch (Exception e) {
                log.warn("{}缓存Redis更新异常: {}", cacheName, e.getMessage());
            }
        }
    }

    /**
     * 删除缓存
     *
     * @param key 缓存键
     */
    public void remove(K key) {
        // 删除本地缓存
        localCache.invalidate(key);
        
        // 删除Redis缓存
        try {
            redisTemplate.delete(key);
            log.debug("{}缓存删除成功: {}", cacheName, key);
        } catch (Exception e) {
            log.warn("{}缓存Redis删除异常: {}", cacheName, e.getMessage());
        }
    }

    /**
     * 清空所有缓存
     */
    public void clear() {
        // 清空本地缓存
        localCache.invalidateAll();
        
        log.info("{}本地缓存已清空", cacheName);
        // 注意：不提供清空Redis所有缓存的方法，避免误操作
    }

    /**
     * 获取缓存统计信息
     *
     * @return 缓存统计信息
     */
    public String getStats() {
        return String.format("%s缓存统计 - 命中率: %.2f%%, 加载成功次数: %d, 加载失败次数: %d",
                cacheName,
                localCache.stats().hitRate() * 100,
                localCache.stats().loadSuccessCount(),
                localCache.stats().loadFailureCount());
    }
}