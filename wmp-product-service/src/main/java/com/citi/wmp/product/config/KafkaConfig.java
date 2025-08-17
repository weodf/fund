package com.citi.wmp.product.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Kafka配置类
 */
@Configuration
public class KafkaConfig {

    private static final String PRODUCT_UPDATE_TOPIC = "wmp.product.update";
    private static final String PRODUCT_NAV_TOPIC = "wmp.product.nav";
    private static final String PRODUCT_SALES_TOPIC = "wmp.product.sales";

    private static final int PARTITIONS = 3;
    private static final int REPLICAS = 2;

    /**
     * 创建产品更新事件Topic
     */
    @Bean
    public NewTopic productUpdateTopic() {
        return TopicBuilder.name(PRODUCT_UPDATE_TOPIC)
                .partitions(PARTITIONS)
                .replicas(REPLICAS)
                .build();
    }

    /**
     * 创建产品净值更新事件Topic
     */
    @Bean
    public NewTopic productNavTopic() {
        return TopicBuilder.name(PRODUCT_NAV_TOPIC)
                .partitions(PARTITIONS)
                .replicas(REPLICAS)
                .build();
    }

    /**
     * 创建产品销售更新事件Topic
     */
    @Bean
    public NewTopic productSalesTopic() {
        return TopicBuilder.name(PRODUCT_SALES_TOPIC)
                .partitions(PARTITIONS)
                .replicas(REPLICAS)
                .build();
    }
}