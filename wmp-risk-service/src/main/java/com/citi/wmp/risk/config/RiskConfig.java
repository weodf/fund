package com.citi.wmp.risk.config;

import com.citi.wmp.common.config.RabbitMQConfig;
import org.springframework.amqp.core.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;

/**
 * 风险服务配置
 */
@Configuration
@EnableCaching
@Import(RabbitMQConfig.class)
public class RiskConfig {

    @Value("${risk.queue.order-risk}")
    private String orderRiskQueue;

    @Value("${risk.queue.position-risk}")
    private String positionRiskQueue;

    @Value("${risk.queue.compliance}")
    private String complianceQueue;

    @Value("${risk.exchange.risk}")
    private String riskExchange;

    @Value("${risk.routing-key.order-risk}")
    private String orderRiskRoutingKey;

    @Value("${risk.routing-key.position-risk}")
    private String positionRiskRoutingKey;

    @Value("${risk.routing-key.compliance}")
    private String complianceRoutingKey;

    /**
     * 风险交换机
     */
    @Bean
    public DirectExchange riskExchange() {
        return new DirectExchange(riskExchange);
    }

    /**
     * 订单风险队列
     */
    @Bean
    public Queue orderRiskQueue() {
        return QueueBuilder.durable(orderRiskQueue)
                .withArgument("x-dead-letter-exchange", "${risk.exchange.dlx}")
                .withArgument("x-dead-letter-routing-key", "${risk.routing-key.dlx}")
                .build();
    }

    /**
     * 持仓风险队列
     */
    @Bean
    public Queue positionRiskQueue() {
        return QueueBuilder.durable(positionRiskQueue)
                .withArgument("x-dead-letter-exchange", "${risk.exchange.dlx}")
                .withArgument("x-dead-letter-routing-key", "${risk.routing-key.dlx}")
                .build();
    }

    /**
     * 合规检查队列
     */
    @Bean
    public Queue complianceQueue() {
        return QueueBuilder.durable(complianceQueue)
                .withArgument("x-dead-letter-exchange", "${risk.exchange.dlx}")
                .withArgument("x-dead-letter-routing-key", "${risk.routing-key.dlx}")
                .build();
    }

    /**
     * 订单风险绑定
     */
    @Bean
    public Binding orderRiskBinding() {
        return BindingBuilder.bind(orderRiskQueue())
                .to(riskExchange())
                .with(orderRiskRoutingKey);
    }

    /**
     * 持仓风险绑定
     */
    @Bean
    public Binding positionRiskBinding() {
        return BindingBuilder.bind(positionRiskQueue())
                .to(riskExchange())
                .with(positionRiskRoutingKey);
    }

    /**
     * 合规检查绑定
     */
    @Bean
    public Binding complianceBinding() {
        return BindingBuilder.bind(complianceQueue())
                .to(riskExchange())
                .with(complianceRoutingKey);
    }

    /**
     * Redis缓存管理器
     */
    @Bean
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        var config = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(30))
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new GenericJackson2JsonRedisSerializer()));

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(config)
                .build();
    }

    /**
     * Redis模板
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        var template = new RedisTemplate<String, Object>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());
        return template;
    }
}