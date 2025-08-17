package com.citi.wmp.trading.service;

import com.citi.wmp.common.event.OrderEvent;
import com.citi.wmp.common.event.PositionEvent;
import com.citi.wmp.common.event.MarketPriceEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.util.concurrent.ListenableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class EventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String ORDER_TOPIC = "wmp.order.events";
    private static final String POSITION_TOPIC = "wmp.position.events";
    private static final String MARKET_PRICE_TOPIC = "wmp.market.price.events";

    public void publishOrderEvent(OrderEvent event) {
        String key = event.getOrderId();
        ListenableFuture<SendResult<String, Object>> future = kafkaTemplate.send(ORDER_TOPIC, key, event);
        future.addCallback(
            result -> log.info("Order event sent successfully: {}", event),
            ex -> log.error("Failed to send order event: {}", event, ex)
        );
    }

    public void publishPositionEvent(PositionEvent event) {
        String key = event.getPositionId();
        ListenableFuture<SendResult<String, Object>> future = kafkaTemplate.send(POSITION_TOPIC, key, event);
        future.addCallback(
            result -> log.info("Position event sent successfully: {}", event),
            ex -> log.error("Failed to send position event: {}", event, ex)
        );
    }

    public void publishMarketPriceEvent(MarketPriceEvent event) {
        String key = event.getProductId();
        ListenableFuture<SendResult<String, Object>> future = kafkaTemplate.send(MARKET_PRICE_TOPIC, key, event);
        future.addCallback(
            result -> log.info("Market price event sent successfully: {}", event),
            ex -> log.error("Failed to send market price event: {}", event, ex)
        );
    }
}