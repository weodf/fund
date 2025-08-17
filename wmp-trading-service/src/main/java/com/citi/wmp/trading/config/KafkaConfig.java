package com.citi.wmp.trading.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    private static final String ORDER_TOPIC = "wmp.order.events";
    private static final String POSITION_TOPIC = "wmp.position.events";
    private static final String MARKET_PRICE_TOPIC = "wmp.market.price.events";

    @Bean
    public NewTopic orderTopic() {
        return TopicBuilder.name(ORDER_TOPIC)
                .partitions(3)
                .replicas(3)
                .compact()
                .build();
    }

    @Bean
    public NewTopic positionTopic() {
        return TopicBuilder.name(POSITION_TOPIC)
                .partitions(3)
                .replicas(3)
                .compact()
                .build();
    }

    @Bean
    public NewTopic marketPriceTopic() {
        return TopicBuilder.name(MARKET_PRICE_TOPIC)
                .partitions(3)
                .replicas(3)
                .compact()
                .build();
    }
}