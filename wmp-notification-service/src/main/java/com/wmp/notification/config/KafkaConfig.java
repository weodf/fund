package com.wmp.notification.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Kafka配置类
 */
@Configuration
public class KafkaConfig {

    private static final String EMAIL_NOTIFICATION_TOPIC = "wmp.notification.email";
    private static final String SMS_NOTIFICATION_TOPIC = "wmp.notification.sms";
    private static final String PUSH_NOTIFICATION_TOPIC = "wmp.notification.push";

    private static final int PARTITIONS = 3;
    private static final int REPLICAS = 2;

    /**
     * 创建邮件通知Topic
     */
    @Bean
    public NewTopic emailNotificationTopic() {
        return TopicBuilder.name(EMAIL_NOTIFICATION_TOPIC)
                .partitions(PARTITIONS)
                .replicas(REPLICAS)
                .build();
    }

    /**
     * 创建短信通知Topic
     */
    @Bean
    public NewTopic smsNotificationTopic() {
        return TopicBuilder.name(SMS_NOTIFICATION_TOPIC)
                .partitions(PARTITIONS)
                .replicas(REPLICAS)
                .build();
    }

    /**
     * 创建推送通知Topic
     */
    @Bean
    public NewTopic pushNotificationTopic() {
        return TopicBuilder.name(PUSH_NOTIFICATION_TOPIC)
                .partitions(PARTITIONS)
                .replicas(REPLICAS)
                .build();
    }
}