package com.wmp.notification.service;

import com.wmp.common.event.NotificationEvent;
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

    private final KafkaTemplate<String, NotificationEvent> kafkaTemplate;

    private static final String EMAIL_NOTIFICATION_TOPIC = "wmp.notification.email";
    private static final String SMS_NOTIFICATION_TOPIC = "wmp.notification.sms";
    private static final String PUSH_NOTIFICATION_TOPIC = "wmp.notification.push";

    /**
     * 发布邮件通知事件
     */
    public void publishEmailNotification(NotificationEvent event) {
        log.info("Publishing email notification event: {}", event);
        try {
            kafkaTemplate.send(EMAIL_NOTIFICATION_TOPIC, event.getRecipient(), event)
                    .addCallback(
                            result -> log.debug("Email notification event sent successfully"),
                            ex -> log.error("Failed to send email notification event", ex)
                    );
        } catch (Exception e) {
            log.error("Error publishing email notification event", e);
            throw e;
        }
    }

    /**
     * 发布短信通知事件
     */
    public void publishSmsNotification(NotificationEvent event) {
        log.info("Publishing SMS notification event: {}", event);
        try {
            kafkaTemplate.send(SMS_NOTIFICATION_TOPIC, event.getRecipient(), event)
                    .addCallback(
                            result -> log.debug("SMS notification event sent successfully"),
                            ex -> log.error("Failed to send SMS notification event", ex)
                    );
        } catch (Exception e) {
            log.error("Error publishing SMS notification event", e);
            throw e;
        }
    }

    /**
     * 发布推送通知事件
     */
    public void publishPushNotification(NotificationEvent event) {
        log.info("Publishing push notification event: {}", event);
        try {
            kafkaTemplate.send(PUSH_NOTIFICATION_TOPIC, event.getRecipient(), event)
                    .addCallback(
                            result -> log.debug("Push notification event sent successfully"),
                            ex -> log.error("Failed to send push notification event", ex)
                    );
        } catch (Exception e) {
            log.error("Error publishing push notification event", e);
            throw e;
        }
    }
}