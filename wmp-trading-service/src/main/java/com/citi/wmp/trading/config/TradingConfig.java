package com.citi.wmp.trading.config;

import com.citi.wmp.common.config.RabbitMQConfig;
import com.citi.wmp.common.service.RateLimitService;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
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
 * 交易服务配置类
 */
@Configuration
@EnableCaching
@Import(RabbitMQConfig.class)
public class TradingConfig {

    /**
     * 交易订单队列
     */
    public static final String TRADE_ORDER_QUEUE = "trade.order.queue";

    /**
     * 风险评估队列
     */
    public static final String RISK_ASSESSMENT_QUEUE = "risk.assessment.queue";

    /**
     * 持仓更新队列
     */
    public static final String POSITION_UPDATE_QUEUE = "position.update.queue";

    /**
     * 交易订单交换机
     */
    public static final String TRADE_ORDER_EXCHANGE = "trade.order.exchange";

    /**
     * 风险评估交换机
     */
    public static final String RISK_ASSESSMENT_EXCHANGE = "risk.assessment.exchange";

    /**
     * 持仓更新交换机
     */
    public static final String POSITION_UPDATE_EXCHANGE = "position.update.exchange";

    /**
     * 配置RabbitMQ消息转换器
     */
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /**
     * 配置RabbitTemplate
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                        Jackson2JsonMessageConverter messageConverter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter);
        return rabbitTemplate;
    }

    /**
     * 配置交易订单队列
     */
    @Bean
    public Queue tradeOrderQueue() {
        return QueueBuilder.durable(TRADE_ORDER_QUEUE)
                .withArgument("x-dead-letter-exchange", "trade.order.dlx")
                .withArgument("x-dead-letter-routing-key", "trade.order.dlq")
                .build();
    }

    /**
     * 配置风险评估队列
     */
    @Bean
    public Queue riskAssessmentQueue() {
        return QueueBuilder.durable(RISK_ASSESSMENT_QUEUE)
                .withArgument("x-dead-letter-exchange", "risk.assessment.dlx")
                .withArgument("x-dead-letter-routing-key", "risk.assessment.dlq")
                .build();
    }

    /**
     * 配置持仓更新队列
     */
    @Bean
    public Queue positionUpdateQueue() {
        return QueueBuilder.durable(POSITION_UPDATE_QUEUE)
                .withArgument("x-dead-letter-exchange", "position.update.dlx")
                .withArgument("x-dead-letter-routing-key", "position.update.dlq")
                .build();
    }

    /**
     * 配置交易订单交换机
     */
    @Bean
    public DirectExchange tradeOrderExchange() {
        return new DirectExchange(TRADE_ORDER_EXCHANGE);
    }

    /**
     * 配置风险评估交换机
     */
    @Bean
    public DirectExchange riskAssessmentExchange() {
        return new DirectExchange(RISK_ASSESSMENT_EXCHANGE);
    }

    /**
     * 配置持仓更新交换机
     */
    @Bean
    public DirectExchange positionUpdateExchange() {
        return new DirectExchange(POSITION_UPDATE_EXCHANGE);
    }

    /**
     * 绑定交易订单队列到交换机
     */
    @Bean
    public Binding tradeOrderBinding() {
        return BindingBuilder.bind(tradeOrderQueue())
                .to(tradeOrderExchange())
                .with(TRADE_ORDER_QUEUE);
    }

    /**
     * 绑定风险评估队列到交换机
     */
    @Bean
    public Binding riskAssessmentBinding() {
        return BindingBuilder.bind(riskAssessmentQueue())
                .to(riskAssessmentExchange())
                .with(RISK_ASSESSMENT_QUEUE);
    }

    /**
     * 绑定持仓更新队列到交换机
     */
    @Bean
    public Binding positionUpdateBinding() {
        return BindingBuilder.bind(positionUpdateQueue())
                .to(positionUpdateExchange())
                .with(POSITION_UPDATE_QUEUE);
    }

    /**
     * 配置Redis缓存管理器
     */
    @Bean
    public CacheManager cacheManager(RedisConnectionFactory redisConnectionFactory) {
        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(30))
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new GenericJackson2JsonRedisSerializer()))
                .disableCachingNullValues();

        return RedisCacheManager.builder(redisConnectionFactory)
                .cacheDefaults(config)
                .transactionAware()
                .build();
    }

    /**
     * 配置RedisTemplate
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());
        template.setEnableTransactionSupport(true);
        template.afterPropertiesSet();
        return template;
    }

    /**
     * 配置限流服务
     */
    @Bean
    public RateLimitService rateLimitService(RedisTemplate<String, Object> redisTemplate) {
        return new RateLimitService(redisTemplate);
    }
}