package com.citi.wmp.common.event;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 消息事件处理器
 */
@Component
public class EventHandler {

    private final RabbitTemplate rabbitTemplate;

    @Value("${trading.exchange.trade}")
    private String tradeExchange;

    @Value("${trading.routing-key.order}")
    private String orderRoutingKey;

    @Value("${trading.routing-key.position}")
    private String positionRoutingKey;

    @Value("${risk.exchange.risk}")
    private String riskExchange;

    @Value("${risk.routing-key.order-risk}")
    private String orderRiskRoutingKey;

    @Value("${risk.routing-key.position-risk}")
    private String positionRiskRoutingKey;

    @Value("${risk.routing-key.compliance}")
    private String complianceRoutingKey;

    public EventHandler(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * 发送订单事件
     */
    public void sendOrderEvent(OrderEvent event) {
        try {
            rabbitTemplate.convertAndSend(tradeExchange, orderRoutingKey, event);
            System.out.println("Sent order event: " + event);
        } catch (AmqpException e) {
            System.out.println("Failed to send order event: " + event + ", error: " + e);
            throw e;
        }
    }

    /**
     * 发送持仓事件
     */
    public void sendPositionEvent(PositionEvent event) {
        try {
            rabbitTemplate.convertAndSend(tradeExchange, positionRoutingKey, event);
            System.out.println("Sent position event: " + event);
        } catch (AmqpException e) {
            System.out.println("Failed to send position event: " + event + ", error: " + e);
            throw e;
        }
    }

    /**
     * 发送市场价格事件
     */
    public void sendMarketPriceEvent(MarketPriceEvent event) {
        try {
            rabbitTemplate.convertAndSend(tradeExchange, "market.price", event);
            System.out.println("Sent market price event: " + event);
        } catch (AmqpException e) {
            System.out.println("Failed to send market price event: " + event + ", error: " + e);
            throw e;
        }
    }

    /**
     * 发送订单风控检查事件
     */
    public void sendOrderRiskCheckEvent(OrderEvent event) {
        try {
            rabbitTemplate.convertAndSend(riskExchange, orderRiskRoutingKey, event);
            System.out.println("Sent order risk check event: " + event);
        } catch (AmqpException e) {
            System.out.println("Failed to send order risk check event: " + event + ", error: " + e);
            throw e;
        }
    }

    /**
     * 发送持仓风控检查事件
     */
    public void sendPositionRiskCheckEvent(PositionEvent event) {
        try {
            rabbitTemplate.convertAndSend(riskExchange, positionRiskRoutingKey, event);
            System.out.println("Sent position risk check event: " + event);
        } catch (AmqpException e) {
            System.out.println("Failed to send position risk check event: " + event + ", error: " + e);
            throw e;
        }
    }

    /**
     * 发送合规检查事件
     */
    public void sendComplianceCheckEvent(OrderEvent event) {
        try {
            rabbitTemplate.convertAndSend(riskExchange, complianceRoutingKey, event);
            System.out.println("Sent compliance check event: " + event);
        } catch (AmqpException e) {
            System.out.println("Failed to send compliance check event: " + event + ", error: " + e);
            throw e;
        }
    }
}