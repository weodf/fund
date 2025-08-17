package com.citi.wmp.risk.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Kafka配置类
 */
@Configuration
public class KafkaConfig {

    private static final String ORDER_RISK_TOPIC = "wmp.risk.order";
    private static final String POSITION_RISK_TOPIC = "wmp.risk.position";
    private static final String COMPLIANCE_TOPIC = "wmp.risk.compliance";

    private static final int NUM_PARTITIONS = 3;
    private static final short REPLICATION_FACTOR = 3;

    @Bean
    public NewTopic orderRiskTopic() {
        return TopicBuilder.name(ORDER_RISK_TOPIC)
                .partitions(NUM_PARTITIONS)
                .replicas(REPLICATION_FACTOR)
                .build();
    }

    @Bean
    public NewTopic positionRiskTopic() {
        return TopicBuilder.name(POSITION_RISK_TOPIC)
                .partitions(NUM_PARTITIONS)
                .replicas(REPLICATION_FACTOR)
                .build();
    }

    @Bean
    public NewTopic complianceTopic() {
        return TopicBuilder.name(COMPLIANCE_TOPIC)
                .partitions(NUM_PARTITIONS)
                .replicas(REPLICATION_FACTOR)
                .build();
    }
}