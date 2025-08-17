package com.citi.wmp.common.ratelimit;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

@Service
public class RateLimitService {



    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private RedisScript<Long> rateLimitScript;

    public boolean checkTradeLimit(String accountId, double amount) {
        String key = String.format("trade:limit:%s", accountId);
        
        try {
            Long result = redisTemplate.execute(
                rateLimitScript,
                Collections.singletonList(key),
                amount,
                Duration.ofDays(1).getSeconds()
            );

            if (result != null && result == 1) {
                System.out.println(String.format("Trade limit check passed for account: %s, amount: %f", accountId, amount));
                return true;
            } else {
                System.out.println(String.format("Trade limit exceeded for account: %s, amount: %f", accountId, amount));
                return false;
            }
        } catch (Exception e) {
            System.out.println(String.format("Error checking trade limit for account: %s, error: %s", accountId, e.getMessage()));
            return false;
        }
    }

    public boolean checkTradeLimit_Exceeded(String accountId, double amount) {
        String key = String.format("trade:limit:%s", accountId);
        
        try {
            redisTemplate.opsForValue().set(key, amount);
            redisTemplate.expire(key, Duration.ofDays(1).getSeconds(), TimeUnit.SECONDS);
            
            System.out.println(String.format("Trade limit set for account: %s, amount: %f", accountId, amount));
            return true;
        } catch (Exception e) {
            System.out.println(String.format("Error setting trade limit for account: %s, error: %s", accountId, e.getMessage()));
            return false;
        }
    }
}