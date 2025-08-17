package com.citi.wmp.common.lock;

import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 分布式锁工具类
 * <p>
 * 基于Redisson实现的分布式锁，用于处理高并发场景下的数据一致性问题。
 * 提供了多种加锁方式，包括：
 * 1. 普通锁：尝试获取锁，如果获取不到则立即返回失败
 * 2. 等待锁：尝试获取锁，如果获取不到则等待一段时间，超时后返回失败
 * 3. 自动续期锁：获取锁后，如果业务逻辑执行时间过长，自动延长锁的持有时间
 * 
 * @author Wealth Management Platform Team
 */
@Component
public class DistributedLock {

    private final RedissonClient redissonClient;

    @Autowired
    public DistributedLock(RedissonClient redissonClient) {
        this.redissonClient = redissonClient;
    }

    /**
     * 尝试获取锁并执行业务逻辑，不等待
     *
     * @param lockKey     锁的键
     * @param supplier    获取锁成功后执行的业务逻辑
     * @param <T>         返回值类型
     * @return 业务逻辑的执行结果，如果获取锁失败则返回null
     */
    public <T> T tryLock(String lockKey, Supplier<T> supplier) {
        return tryLock(lockKey, 0, 30, supplier);
    }

    /**
     * 尝试获取锁并执行业务逻辑，支持等待
     *
     * @param lockKey     锁的键
     * @param waitTime    等待获取锁的最大时间，单位秒，0表示不等待
     * @param leaseTime   持有锁的时间，单位秒，超过这个时间锁会自动释放
     * @param supplier    获取锁成功后执行的业务逻辑
     * @param <T>         返回值类型
     * @return 业务逻辑的执行结果，如果获取锁失败则返回null
     */
    public <T> T tryLock(String lockKey, long waitTime, long leaseTime, Supplier<T> supplier) {
        // 获取锁对象
        RLock lock = redissonClient.getLock(getLockKey(lockKey));
        boolean locked = false;
        
        try {
            // 尝试获取锁
            locked = lock.tryLock(waitTime, leaseTime, TimeUnit.SECONDS);
            if (locked) {
                // 获取锁成功，执行业务逻辑
                System.out.println(String.format("获取分布式锁成功: %s", lockKey));
                return supplier.get();
            } else {
                // 获取锁失败
                System.out.println(String.format("获取分布式锁失败: %s", lockKey));
                return null;
            }
        } catch (InterruptedException e) {
            System.out.println(String.format("获取分布式锁被中断: %s, error: %s", lockKey, e.getMessage()));
            Thread.currentThread().interrupt();
            return null;
        } catch (Exception e) {
            System.out.println(String.format("执行业务逻辑异常: %s, error: %s", lockKey, e.getMessage()));
            throw e;
        } finally {
            // 释放锁
            if (locked && lock.isHeldByCurrentThread()) {
                lock.unlock();
                System.out.println(String.format("释放分布式锁: %s", lockKey));
            }
        }
    }

    /**
     * 获取锁并执行业务逻辑，支持锁自动续期
     * <p>
     * 该方法使用Redisson的自动续期机制，适合执行时间不确定的业务逻辑
     * 锁会一直持有直到业务逻辑执行完毕或者发生异常
     *
     * @param lockKey     锁的键
     * @param waitTime    等待获取锁的最大时间，单位秒，0表示不等待
     * @param supplier    获取锁成功后执行的业务逻辑
     * @param <T>         返回值类型
     * @return 业务逻辑的执行结果，如果获取锁失败则返回null
     */
    public <T> T lockWithWatchdog(String lockKey, long waitTime, Supplier<T> supplier) {
        // 获取锁对象
        RLock lock = redissonClient.getLock(getLockKey(lockKey));
        boolean locked = false;
        
        try {
            // 尝试获取锁，不设置leaseTime，使用Redisson的看门狗机制自动续期
            locked = lock.tryLock(waitTime, TimeUnit.SECONDS);
            if (locked) {
                // 获取锁成功，执行业务逻辑
                System.out.println(String.format("获取分布式锁(自动续期)成功: %s", lockKey));
                return supplier.get();
            } else {
                // 获取锁失败
                System.out.println(String.format("获取分布式锁(自动续期)失败: %s", lockKey));
                return null;
            }
        } catch (InterruptedException e) {
            System.out.println(String.format("获取分布式锁(自动续期)被中断: %s, error: %s", lockKey, e.getMessage()));
            Thread.currentThread().interrupt();
            return null;
        } catch (Exception e) {
            System.out.println(String.format("执行业务逻辑异常: %s, error: %s", lockKey, e.getMessage()));
            throw e;
        } finally {
            // 释放锁
            if (locked && lock.isHeldByCurrentThread()) {
                lock.unlock();
                System.out.println(String.format("释放分布式锁(自动续期): %s", lockKey));
            }
        }
    }

    /**
     * 构建锁的键名
     * <p>
     * 添加统一前缀，避免与其他业务冲突
     *
     * @param lockKey 业务锁键
     * @return 完整的锁键名
     */
    private String getLockKey(String lockKey) {
        return "wmp:lock:" + lockKey;
    }
}