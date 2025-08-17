package com.citi.wmp.account.service;

import com.citi.wmp.common.event.AccountEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * 事件发布服务
 */
@Service
@RequiredArgsConstructor
public class EventPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    private static final String ACCOUNT_UPDATE_TOPIC = "wmp.account.update";
    private static final String ACCOUNT_BALANCE_TOPIC = "wmp.account.balance";
    private static final String ACCOUNT_STATUS_TOPIC = "wmp.account.status";

    /**
     * 发布账户更新事件
     */
    public void publishAccountUpdate(AccountEvent event) {
        publishEvent(ACCOUNT_UPDATE_TOPIC, event);
    }

    /**
     * 发布余额变更事件
     */
    public void publishBalanceChange(AccountEvent event) {
        publishEvent(ACCOUNT_BALANCE_TOPIC, event);
    }

    /**
     * 发布状态变更事件
     */
    public void publishStatusChange(AccountEvent event) {
        publishEvent(ACCOUNT_STATUS_TOPIC, event);
    }

    /**
     * 发布事件到指定Topic
     */
    private void publishEvent(String topic, AccountEvent event) {
        try {
            String message = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(topic, event.getAccountId(), message)
                    .addCallback(
                            result -> System.out.println("Successfully sent event to " + topic + ": " + event),
                            ex -> System.out.println("Failed to send event to " + topic + ": " + event + ", error: " + ex)
                    );
        } catch (Exception e) {
            System.out.println("Failed to serialize event: " + event + ", error: " + e);
            throw new RuntimeException("Failed to publish event", e);
        }
    }
}