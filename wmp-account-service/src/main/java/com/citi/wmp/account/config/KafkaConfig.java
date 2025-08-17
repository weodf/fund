package com.citi.wmp.account.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Kafka配置类
 */
@Configuration
public class KafkaConfig {

    private static final String ACCOUNT_UPDATE_TOPIC = "wmp.account.update";
    private static final String ACCOUNT_BALANCE_TOPIC = "wmp.account.balance";
    private static final String ACCOUNT_STATUS_TOPIC = "wmp.account.status";

    private static final int NUM_PARTITIONS = 3;
    private static final short REPLICATION_FACTOR = 3;

    @Bean
    public NewTopic accountUpdateTopic() {
        return TopicBuilder.name(ACCOUNT_UPDATE_TOPIC)
                .partitions(NUM_PARTITIONS)
                .replicas(REPLICATION_FACTOR)
                .build();
    }

    @Bean
    public NewTopic accountBalanceTopic() {
        return TopicBuilder.name(ACCOUNT_BALANCE_TOPIC)
                .partitions(NUM_PARTITIONS)
                .replicas(REPLICATION_FACTOR)
                .build();
    }

    @Bean
    public NewTopic accountStatusTopic() {
        return TopicBuilder.name(ACCOUNT_STATUS_TOPIC)
                .partitions(NUM_PARTITIONS)
                .replicas(REPLICATION_FACTOR)
                .build();
    }
}