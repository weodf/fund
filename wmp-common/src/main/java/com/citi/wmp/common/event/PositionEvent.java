package com.citi.wmp.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 持仓事件
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class PositionEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 持仓ID
     */
    private String positionId;

    /**
     * 账户ID
     */
    private String accountId;

    /**
     * 产品ID
     */
    private String productId;

    /**
     * 数量
     */
    private BigDecimal quantity;

    /**
     * 数量变化
     */
    private BigDecimal quantityChange;

    /**
     * 市值
     */
    private BigDecimal marketValue;

    /**
     * 持仓状态
     */
    private String positionStatus;

    /**
     * 事件类型
     */
    private PositionEventType eventType;

    /**
     * 事件时间
     */
    private LocalDateTime eventTime;

    /**
     * 事件类型枚举
     */
    public enum PositionEventType {
        POSITION_CREATED,     // 持仓创建
        POSITION_UPDATED,     // 持仓更新
        POSITION_FROZEN,      // 持仓冻结
        POSITION_UNFROZEN,    // 持仓解冻
        POSITION_SETTLED,     // 持仓结算
        POSITION_RISK_CHECK   // 持仓风控检查
    }

    /**
     * 创建持仓创建事件
     */
    public static PositionEvent createPositionCreatedEvent(String positionId, String accountId,
            String productId, BigDecimal quantity) {
        return PositionEvent.builder()
                .positionId(positionId)
                .accountId(accountId)
                .productId(productId)
                .quantity(quantity)
                .positionStatus("ACTIVE")
                .eventType(PositionEventType.POSITION_CREATED)
                .eventTime(LocalDateTime.now())
                .build();
    }

    /**
     * 创建持仓更新事件
     */
    public static PositionEvent createPositionUpdatedEvent(String positionId, String accountId,
            String productId, BigDecimal quantityChange) {
        return PositionEvent.builder()
                .positionId(positionId)
                .accountId(accountId)
                .productId(productId)
                .quantityChange(quantityChange)
                .eventType(PositionEventType.POSITION_UPDATED)
                .eventTime(LocalDateTime.now())
                .build();
    }

    /**
     * 创建持仓冻结事件
     */
    public static PositionEvent createPositionFrozenEvent(String positionId, String accountId,
            String productId, BigDecimal quantity) {
        return PositionEvent.builder()
                .positionId(positionId)
                .accountId(accountId)
                .productId(productId)
                .quantity(quantity)
                .eventType(PositionEventType.POSITION_FROZEN)
                .eventTime(LocalDateTime.now())
                .build();
    }

    /**
     * 创建持仓解冻事件
     */
    public static PositionEvent createPositionUnfrozenEvent(String positionId, String accountId,
            String productId, BigDecimal quantity) {
        return PositionEvent.builder()
                .positionId(positionId)
                .accountId(accountId)
                .productId(productId)
                .quantity(quantity)
                .eventType(PositionEventType.POSITION_UNFROZEN)
                .eventTime(LocalDateTime.now())
                .build();
    }

    /**
     * 创建持仓结算事件
     */
    public static PositionEvent createPositionSettledEvent(String positionId, String accountId,
            String productId) {
        return PositionEvent.builder()
                .positionId(positionId)
                .accountId(accountId)
                .productId(productId)
                .eventType(PositionEventType.POSITION_SETTLED)
                .eventTime(LocalDateTime.now())
                .build();
    }

    /**
     * 创建持仓风控检查事件
     */
    public static PositionEvent createPositionRiskCheckEvent(String positionId, String accountId,
            String productId, BigDecimal marketValue) {
        return PositionEvent.builder()
                .positionId(positionId)
                .accountId(accountId)
                .productId(productId)
                .marketValue(marketValue)
                .eventType(PositionEventType.POSITION_RISK_CHECK)
                .eventTime(LocalDateTime.now())
                .build();
    }
}