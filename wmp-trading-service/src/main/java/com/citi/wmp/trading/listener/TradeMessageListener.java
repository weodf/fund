package com.citi.wmp.trading.listener;

import com.citi.wmp.common.event.OrderEvent;
import com.citi.wmp.common.event.PositionEvent;
import com.citi.wmp.common.event.MarketPriceEvent;
import com.citi.wmp.trading.service.OrderService;
import com.citi.wmp.trading.service.PositionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TradeMessageListener {

    private final OrderService orderService;
    private final PositionService positionService;

    private static final String ORDER_TOPIC = "wmp.order.events";
    private static final String POSITION_TOPIC = "wmp.position.events";
    private static final String MARKET_PRICE_TOPIC = "wmp.market.price.events";

    @KafkaListener(topics = ORDER_TOPIC)
    public void handleOrderEvent(OrderEvent event) {
        log.info("Received order event: {}", event);
        try {
            switch (event.getEventType()) {
                case ORDER_CREATED:
                    orderService.handleOrderCreated(event);
                    break;
                case ORDER_CANCELLED:
                    orderService.handleOrderCancelled(event);
                    break;
                case ORDER_PROCESSED:
                    orderService.handleOrderProcessed(event);
                    break;
                case ORDER_SETTLED:
                    orderService.handleOrderSettled(event);
                    break;
                case RISK_CHECK:
                    orderService.handleRiskCheck(event);
                    break;
                case COMPLIANCE_CHECK:
                    orderService.handleComplianceCheck(event);
                    break;
                default:
                    log.warn("Unknown order event type: {}", event.getEventType());
            }
        } catch (Exception e) {
            log.error("Error handling order event: {}", event, e);
        }
    }

    @KafkaListener(topics = POSITION_TOPIC)
    public void handlePositionEvent(PositionEvent event) {
        log.info("Received position event: {}", event);
        try {
            switch (event.getEventType()) {
                case POSITION_CREATED:
                    positionService.handlePositionCreated(event);
                    break;
                case POSITION_UPDATED:
                    positionService.handlePositionUpdated(event);
                    break;
                case POSITION_FROZEN:
                    positionService.handlePositionFrozen(event);
                    break;
                case POSITION_UNFROZEN:
                    positionService.handlePositionUnfrozen(event);
                    break;
                case POSITION_SETTLED:
                    positionService.handlePositionSettled(event);
                    break;
                case RISK_CHECK:
                    positionService.handleRiskCheck(event);
                    break;
                default:
                    log.warn("Unknown position event type: {}", event.getEventType());
            }
        } catch (Exception e) {
            log.error("Error handling position event: {}", event, e);
        }
    }

    @KafkaListener(topics = MARKET_PRICE_TOPIC)
    public void handleMarketPriceEvent(MarketPriceEvent event) {
        log.info("Received market price event: {}", event);
        try {
            switch (event.getEventType()) {
                case PRICE_UPDATED:
                    positionService.handleMarketPriceUpdated(event);
                    break;
                case PRICE_ALERT:
                    positionService.handleMarketPriceAlert(event);
                    break;
                case TRADING_HALTED:
                    positionService.handleTradingHalted(event);
                    break;
                case TRADING_RESUMED:
                    positionService.handleTradingResumed(event);
                    break;
                default:
                    log.warn("Unknown market price event type: {}", event.getEventType());
            }
        } catch (Exception e) {
            log.error("Error handling market price event: {}", event, e);
        }
    }
}

import com.citi.wmp.common.event.OrderEvent;
import com.citi.wmp.common.event.RiskAssessmentEvent;
import com.citi.wmp.trading.service.TradeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 交易消息监听器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TradeMessageListener {

    private final TradeService tradeService;

    /**
     * 处理订单事件
     */
    @RabbitListener(queues = "${trading.queue.order}")
    public void handleOrderEvent(OrderEvent event) {
        log.info("Received order event: {}", event);
        try {
            switch (event.getEventType()) {
                case ORDER_CREATED:
                    tradeService.processOrder(event.getOrderNo());
                    break;
                case ORDER_CANCELLED:
                    tradeService.cancelOrder(event.getOrderNo(), event.getReason());
                    break;
                case ORDER_SETTLED:
                    tradeService.confirmOrderSettlement(event.getOrderNo());
                    break;
                default:
                    log.warn("Unknown order event type: {}", event.getEventType());
            }
        } catch (Exception e) {
            log.error("Failed to handle order event: {}", event, e);
            throw e; // 重新抛出异常，触发消息重试机制
        }
    }

    /**
     * 处理风险评估事件
     */
    @RabbitListener(queues = "${trading.queue.risk}")
    public void handleRiskAssessmentEvent(RiskAssessmentEvent event) {
        log.info("Received risk assessment event: {}", event);
        try {
            tradeService.updateOrderRiskScore(event.getOrderNo(), event.getRiskScore());
        } catch (Exception e) {
            log.error("Failed to handle risk assessment event: {}", event, e);
            throw e; // 重新抛出异常，触发消息重试机制
        }
    }
}