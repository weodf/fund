package com.citi.wmp.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单事件
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 账户ID
     */
    private String accountId;

    /**
     * 产品ID
     */
    private String productId;

    /**
     * 订单类型
     */
    private String orderType;

    /**
     * 订单状态
     */
    private String orderStatus;

    /**
     * 数量
     */
    private BigDecimal quantity;

    /**
     * 价格
     */
    private BigDecimal price;

    /**
     * 金额
     */
    private BigDecimal amount;

    /**
     * 币种
     */
    private String currency;

    /**
     * 事件类型
     */
    private OrderEventType eventType;

    /**
     * 事件时间
     */
    private LocalDateTime eventTime;

    /**
     * 事件类型枚举
     */
    public enum OrderEventType {
        ORDER_CREATED,        // 订单创建
        ORDER_CANCELLED,      // 订单取消
        ORDER_PROCESSED,      // 订单处理
        ORDER_SETTLED,        // 订单结算
        ORDER_RISK_CHECK,     // 订单风控检查
        ORDER_COMPLIANCE      // 订单合规检查
    }

    /**
     * 创建订单创建事件
     */
    public static OrderEvent createOrderCreatedEvent(String orderNo, String accountId,
            String productId, String orderType, BigDecimal quantity, BigDecimal price,
            BigDecimal amount, String currency) {
        return OrderEvent.builder()
                .orderNo(orderNo)
                .accountId(accountId)
                .productId(productId)
                .orderType(orderType)
                .orderStatus("PENDING")
                .quantity(quantity)
                .price(price)
                .amount(amount)
                .currency(currency)
                .eventType(OrderEventType.ORDER_CREATED)
                .eventTime(LocalDateTime.now())
                .build();
    }

    /**
     * 创建订单取消事件
     */
    public static OrderEvent createOrderCancelledEvent(String orderNo) {
        return OrderEvent.builder()
                .orderNo(orderNo)
                .eventType(OrderEventType.ORDER_CANCELLED)
                .eventTime(LocalDateTime.now())
                .build();
    }

    /**
     * 创建订单处理事件
     */
    public static OrderEvent createOrderProcessedEvent(String orderNo) {
        return OrderEvent.builder()
                .orderNo(orderNo)
                .eventType(OrderEventType.ORDER_PROCESSED)
                .eventTime(LocalDateTime.now())
                .build();
    }

    /**
     * 创建订单结算事件
     */
    public static OrderEvent createOrderSettledEvent(String orderNo) {
        return OrderEvent.builder()
                .orderNo(orderNo)
                .eventType(OrderEventType.ORDER_SETTLED)
                .eventTime(LocalDateTime.now())
                .build();
    }

    /**
     * 创建订单风控检查事件
     */
    public static OrderEvent createOrderRiskCheckEvent(String orderNo, String accountId,
            String productId, BigDecimal amount) {
        return OrderEvent.builder()
                .orderNo(orderNo)
                .accountId(accountId)
                .productId(productId)
                .amount(amount)
                .eventType(OrderEventType.ORDER_RISK_CHECK)
                .eventTime(LocalDateTime.now())
                .build();
    }

    /**
     * 创建订单合规检查事件
     */
    public static OrderEvent createOrderComplianceEvent(String orderNo, String accountId,
            String productId, BigDecimal amount) {
        return OrderEvent.builder()
                .orderNo(orderNo)
                .accountId(accountId)
                .productId(productId)
                .amount(amount)
                .eventType(OrderEventType.ORDER_COMPLIANCE)
                .eventTime(LocalDateTime.now())
                .build();
    }
}