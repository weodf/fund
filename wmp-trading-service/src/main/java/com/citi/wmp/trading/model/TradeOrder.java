package com.citi.wmp.trading.model;

import com.citi.wmp.common.model.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 交易订单实体
 */
@Entity
@Table(name = "trade_orders")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TradeOrder extends BaseEntity {

    @Column(name = "order_no", nullable = false, unique = true, length = 32)
    private String orderNo;

    @Column(name = "account_id", nullable = false)
    private String accountId;

    @Column(name = "product_id", nullable = false)
    private String productId;

    @Enumerated(EnumType.STRING)
    @Column(name = "order_type", nullable = false, length = 20)
    private OrderType orderType;

    @Enumerated(EnumType.STRING)
    @Column(name = "order_status", nullable = false, length = 20)
    private OrderStatus orderStatus;

    @Column(name = "quantity", precision = 20, scale = 4)
    private BigDecimal quantity;

    @Column(name = "price", precision = 20, scale = 4)
    private BigDecimal price;

    @Column(name = "total_amount", precision = 20, scale = 4)
    private BigDecimal totalAmount;

    @Column(name = "currency", length = 3)
    private String currency;

    @Column(name = "fee_amount", precision = 20, scale = 4)
    private BigDecimal feeAmount;

    @Column(name = "trade_time")
    private LocalDateTime tradeTime;

    @Column(name = "settlement_time")
    private LocalDateTime settlementTime;

    @Column(name = "cancel_time")
    private LocalDateTime cancelTime;

    @Column(name = "cancel_reason", length = 200)
    private String cancelReason;

    @Column(name = "risk_level", length = 20)
    private String riskLevel;

    @Column(name = "risk_score")
    private Integer riskScore;

    @Column(name = "channel", length = 20)
    private String channel;

    @Column(name = "remarks", length = 500)
    private String remarks;

    /**
     * 订单类型
     */
    public enum OrderType {
        BUY,        // 购买
        SELL,       // 赎回
        TRANSFER,   // 转换
        SUBSCRIBE,  // 认购
        REDEEM      // 赎回
    }

    /**
     * 订单状态
     */
    public enum OrderStatus {
        PENDING,            // 待处理
        PROCESSING,         // 处理中
        RISK_CHECKING,      // 风控检查中
        PAYING,             // 支付中
        SETTLED,            // 已结算
        CANCELLED,          // 已取消
        FAILED              // 失败
    }

    @PrePersist
    public void prePersist() {
        if (orderStatus == null) {
            orderStatus = OrderStatus.PENDING;
        }
        if (tradeTime == null) {
            tradeTime = LocalDateTime.now();
        }
    }
}