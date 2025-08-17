package com.citi.wmp.trading.listener;

import com.citi.wmp.common.event.MarketPriceEvent;
import com.citi.wmp.common.event.PositionEvent;
import com.citi.wmp.trading.service.PositionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * 持仓消息监听器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PositionMessageListener {

    private final PositionService positionService;

    /**
     * 处理持仓更新事件
     */
    @KafkaListener(topics = "${trading.queue.position}", groupId = "${spring.kafka.consumer.group-id}")
    public void handlePositionEvent(PositionEvent event) {
        log.info("Received position event: {}", event);
        try {
            switch (event.getEventType()) {
                case POSITION_UPDATED:
                    positionService.updatePosition(
                            event.getAccountId(),
                            event.getProductId(),
                            event.getQuantityChange());
                    break;
                case POSITION_FROZEN:
                    positionService.freezePosition(
                            event.getAccountId(),
                            event.getProductId(),
                            event.getQuantity());
                    break;
                case POSITION_UNFROZEN:
                    positionService.unfreezePosition(
                            event.getAccountId(),
                            event.getProductId(),
                            event.getQuantity());
                    break;
                case POSITION_SETTLED:
                    positionService.settlePosition(
                            event.getAccountId(),
                            event.getProductId());
                    break;
                default:
                    log.warn("Unknown position event type: {}", event.getEventType());
            }
        } catch (Exception e) {
            log.error("Failed to handle position event: {}", event, e);
            throw e; // 重新抛出异常，触发消息重试机制
        }
    }

    /**
     * 处理市场价格更新事件
     */
    @KafkaListener(topics = "${trading.queue.market-price}", groupId = "${spring.kafka.consumer.group-id}")
    public void handleMarketPriceEvent(MarketPriceEvent event) {
        log.info("Received market price event: {}", event);
        try {
            positionService.updatePositionValue(
                    event.getProductId(),
                    event.getMarketPrice());
        } catch (Exception e) {
            log.error("Failed to handle market price event: {}", event, e);
            throw e; // 重新抛出异常，触发消息重试机制
        }
    }
}