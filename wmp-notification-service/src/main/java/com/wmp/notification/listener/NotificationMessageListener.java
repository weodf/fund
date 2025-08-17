package com.wmp.notification.listener;

import com.wmp.notification.service.NotificationService;
import com.wmp.common.event.NotificationEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * 通知服务消息监听器
 */
@Component
@RequiredArgsConstructor
public class NotificationMessageListener {

    private final NotificationService notificationService;

    private static final String EMAIL_NOTIFICATION_TOPIC = "wmp.notification.email";
    private static final String SMS_NOTIFICATION_TOPIC = "wmp.notification.sms";
    private static final String PUSH_NOTIFICATION_TOPIC = "wmp.notification.push";

    /**
     * 处理邮件通知事件
     */
    @KafkaListener(topics = EMAIL_NOTIFICATION_TOPIC)
    public void handleEmailNotification(NotificationEvent event) {
        System.out.println("Received email notification event: " + event);
        try {
            notificationService.sendEmailNotification(
                    event.getRecipient(),
                    event.getSubject(),
                    event.getContent(),
                    event.getTemplateId(),
                    event.getTemplateParams());
        } catch (Exception e) {
            System.out.println("Failed to handle email notification event: " + event + ", error: " + e);
            throw e; // 重新抛出异常，触发消息重试机制
        }
    }

    /**
     * 处理短信通知事件
     */
    @KafkaListener(topics = SMS_NOTIFICATION_TOPIC)
    public void handleSmsNotification(NotificationEvent event) {
        System.out.println("Received SMS notification event: " + event);
        try {
            notificationService.sendSmsNotification(
                    event.getRecipient(),
                    event.getContent(),
                    event.getTemplateId(),
                    event.getTemplateParams());
        } catch (Exception e) {
            System.out.println("Failed to handle SMS notification event: " + event + ", error: " + e);
            throw e; // 重新抛出异常，触发消息重试机制
        }
    }

    /**
     * 处理推送通知事件
     */
    @KafkaListener(topics = PUSH_NOTIFICATION_TOPIC)
    public void handlePushNotification(NotificationEvent event) {
        System.out.println("Received push notification event: " + event);
        try {
            notificationService.sendPushNotification(
                    event.getRecipient(),
                    event.getTitle(),
                    event.getContent(),
                    event.getTemplateId(),
                    event.getTemplateParams());
        } catch (Exception e) {
            System.out.println("Failed to handle push notification event: " + event + ", error: " + e);
            throw e; // 重新抛出异常，触发消息重试机制
        }
    }
}