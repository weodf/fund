package com.citi.wmp.product.service;

import com.citi.wmp.common.event.ProductEvent;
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

    private final KafkaTemplate<String, ProductEvent> kafkaTemplate;

    private static final String PRODUCT_UPDATE_TOPIC = "wmp.product.update";
    private static final String PRODUCT_NAV_TOPIC = "wmp.product.nav";
    private static final String PRODUCT_SALES_TOPIC = "wmp.product.sales";

    /**
     * 发布产品更新事件
     */
    public void publishProductUpdate(ProductEvent event) {
        System.out.println("Publishing product update event: " + event);
        try {
            kafkaTemplate.send(PRODUCT_UPDATE_TOPIC, event.getProductId(), event)
                    .addCallback(
                            result -> System.out.println("Product update event sent successfully"),
                            ex -> System.out.println("Failed to send product update event" + ex)
                    );
        } catch (Exception e) {
            System.out.println("Error publishing product update event" + e);
            throw e;
        }
    }

    /**
     * 发布产品净值更新事件
     */
    public void publishNavUpdate(ProductEvent event) {
        System.out.println("Publishing NAV update event: " + event);
        try {
            kafkaTemplate.send(PRODUCT_NAV_TOPIC, event.getProductId(), event)
                    .addCallback(
                            result -> System.out.println("NAV update event sent successfully"),
                            ex -> System.out.println("Failed to send NAV update event" + ex)
                    );
        } catch (Exception e) {
            System.out.println("Error publishing NAV update event" + e);
            throw e;
        }
    }

    /**
     * 发布产品销售更新事件
     */
    public void publishSalesUpdate(ProductEvent event) {
        System.out.println("Publishing sales update event: " + event);
        try {
            kafkaTemplate.send(PRODUCT_SALES_TOPIC, event.getProductId(), event)
                    .addCallback(
                            result -> System.out.println("Sales update event sent successfully"),
                            ex -> System.out.println("Failed to send sales update event" + ex)
                    );
        } catch (Exception e) {
            System.out.println("Error publishing sales update event" + e);
            throw e;
        }
    }
}