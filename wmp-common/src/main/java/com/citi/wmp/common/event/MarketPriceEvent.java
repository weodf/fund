package com.citi.wmp.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 市场价格事件
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class MarketPriceEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 产品ID
     */
    private String productId;

    /**
     * 市场价格
     */
    private BigDecimal marketPrice;

    /**
     * 价格变化百分比
     */
    private BigDecimal priceChangePercent;

    /**
     * 交易量
     */
    private BigDecimal volume;

    /**
     * 交易金额
     */
    private BigDecimal amount;

    /**
     * 币种
     */
    private String currency;

    /**
     * 价格时间
     */
    private LocalDateTime priceTime;

    /**
     * 事件类型
     */
    private MarketPriceEventType eventType;

    /**
     * 事件时间
     */
    private LocalDateTime eventTime;

    /**
     * 事件类型枚举
     */
    public enum MarketPriceEventType {
        PRICE_UPDATED,        // 价格更新
        PRICE_ALERT,          // 价格预警
        TRADING_SUSPENDED,    // 交易暂停
        TRADING_RESUMED       // 交易恢复
    }

    /**
     * 创建价格更新事件
     */
    public static MarketPriceEvent createPriceUpdatedEvent(String productId, BigDecimal marketPrice,
            BigDecimal priceChangePercent, String currency) {
        return MarketPriceEvent.builder()
                .productId(productId)
                .marketPrice(marketPrice)
                .priceChangePercent(priceChangePercent)
                .currency(currency)
                .priceTime(LocalDateTime.now())
                .eventType(MarketPriceEventType.PRICE_UPDATED)
                .eventTime(LocalDateTime.now())
                .build();
    }

    /**
     * 创建价格预警事件
     */
    public static MarketPriceEvent createPriceAlertEvent(String productId, BigDecimal marketPrice,
            BigDecimal priceChangePercent, String currency) {
        return MarketPriceEvent.builder()
                .productId(productId)
                .marketPrice(marketPrice)
                .priceChangePercent(priceChangePercent)
                .currency(currency)
                .priceTime(LocalDateTime.now())
                .eventType(MarketPriceEventType.PRICE_ALERT)
                .eventTime(LocalDateTime.now())
                .build();
    }

    /**
     * 创建交易暂停事件
     */
    public static MarketPriceEvent createTradingSuspendedEvent(String productId, BigDecimal marketPrice,
            String currency) {
        return MarketPriceEvent.builder()
                .productId(productId)
                .marketPrice(marketPrice)
                .currency(currency)
                .priceTime(LocalDateTime.now())
                .eventType(MarketPriceEventType.TRADING_SUSPENDED)
                .eventTime(LocalDateTime.now())
                .build();
    }

    /**
     * 创建交易恢复事件
     */
    public static MarketPriceEvent createTradingResumedEvent(String productId, BigDecimal marketPrice,
            String currency) {
        return MarketPriceEvent.builder()
                .productId(productId)
                .marketPrice(marketPrice)
                .currency(currency)
                .priceTime(LocalDateTime.now())
                .eventType(MarketPriceEventType.TRADING_RESUMED)
                .eventTime(LocalDateTime.now())
                .build();
    }
}