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
 * 交易持仓实体
 */
@Entity
@Table(name = "positions",
       uniqueConstraints = @UniqueConstraint(columnNames = {"account_id", "product_id"}))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Position extends BaseEntity {

    @Column(name = "account_id", nullable = false)
    private String accountId;

    @Column(name = "product_id", nullable = false)
    private String productId;

    @Column(name = "quantity", precision = 20, scale = 4)
    private BigDecimal quantity;

    @Column(name = "average_cost", precision = 20, scale = 4)
    private BigDecimal averageCost;

    @Column(name = "market_price", precision = 20, scale = 4)
    private BigDecimal marketPrice;

    @Column(name = "market_value", precision = 20, scale = 4)
    private BigDecimal marketValue;

    @Column(name = "unrealized_pnl", precision = 20, scale = 4)
    private BigDecimal unrealizedPnL;

    @Column(name = "realized_pnl", precision = 20, scale = 4)
    private BigDecimal realizedPnL;

    @Column(name = "currency", length = 3)
    private String currency;

    @Column(name = "lock_quantity", precision = 20, scale = 4)
    private BigDecimal lockQuantity;

    @Column(name = "available_quantity", precision = 20, scale = 4)
    private BigDecimal availableQuantity;

    @Column(name = "last_trade_time")
    private LocalDateTime lastTradeTime;

    @Column(name = "last_valuation_time")
    private LocalDateTime lastValuationTime;

    @Column(name = "risk_level", length = 20)
    private String riskLevel;

    @Column(name = "risk_score")
    private Integer riskScore;

    @Column(name = "position_status", length = 20)
    @Enumerated(EnumType.STRING)
    private PositionStatus status;

    /**
     * 持仓状态
     */
    public enum PositionStatus {
        ACTIVE,             // 活跃
        FROZEN,             // 冻结
        PENDING_SETTLE,     // 待结算
        CLOSED              // 已关闭
    }

    /**
     * 更新持仓市值和未实现盈亏
     */
    public void updateValuation() {
        if (quantity != null && marketPrice != null) {
            this.marketValue = quantity.multiply(marketPrice);
            if (averageCost != null) {
                this.unrealizedPnL = marketValue.subtract(quantity.multiply(averageCost));
            }
        }
        this.lastValuationTime = LocalDateTime.now();
    }

    /**
     * 更新可用数量
     */
    public void updateAvailableQuantity() {
        if (quantity != null && lockQuantity != null) {
            this.availableQuantity = quantity.subtract(lockQuantity);
        }
    }

    @PrePersist
    public void prePersist() {
        if (status == null) {
            status = PositionStatus.ACTIVE;
        }
        if (lockQuantity == null) {
            lockQuantity = BigDecimal.ZERO;
        }
        updateAvailableQuantity();
        updateValuation();
    }
}