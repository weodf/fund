package com.citi.wmp.account.entity;

import com.citi.wmp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 账户持仓实体类
 * <p>
 * 表示账户中持有的产品信息
 *
 * @author Wealth Management Platform Team
 */
@Entity
@Table(name = "account_holdings", indexes = {
        @Index(name = "idx_account_id", columnList = "accountId"),
        @Index(name = "idx_product_id", columnList = "productId"),
        @Index(name = "idx_product_code", columnList = "productCode"),
        @Index(name = "idx_holding_status", columnList = "status"),
        @Index(name = "idx_purchase_date", columnList = "purchaseDate")
})
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AccountHolding extends BaseEntity {

    /**
     * 关联账户
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    @NotNull(message = "账户不能为空")
    @ToString.Exclude
    private Account account;

    /**
     * 账户ID
     */
    @Column(name = "account_id", insertable = false, updatable = false)
    private Long accountId;

    /**
     * 产品ID
     */
    @Column(name = "product_id", nullable = false)
    @NotNull(message = "产品ID不能为空")
    private Long productId;

    /**
     * 产品代码
     */
    @Column(name = "product_code", nullable = false, length = 32)
    @NotBlank(message = "产品代码不能为空")
    @Size(max = 32, message = "产品代码长度不能超过32个字符")
    private String productCode;

    /**
     * 产品名称
     */
    @Column(name = "product_name", nullable = false, length = 200)
    @NotBlank(message = "产品名称不能为空")
    @Size(max = 200, message = "产品名称长度不能超过200个字符")
    private String productName;

    /**
     * 持仓数量
     */
    @Column(name = "quantity", nullable = false, precision = 19, scale = 4)
    @NotNull(message = "持仓数量不能为空")
    @DecimalMin(value = "0.0", message = "持仓数量不能为负数")
    private BigDecimal quantity;

    /**
     * 可用数量
     */
    @Column(name = "available_quantity", nullable = false, precision = 19, scale = 4)
    @NotNull(message = "可用数量不能为空")
    @DecimalMin(value = "0.0", message = "可用数量不能为负数")
    private BigDecimal availableQuantity;

    /**
     * 冻结数量
     */
    @Column(name = "frozen_quantity", nullable = false, precision = 19, scale = 4)
    @NotNull(message = "冻结数量不能为空")
    @DecimalMin(value = "0.0", message = "冻结数量不能为负数")
    private BigDecimal frozenQuantity;

    /**
     * 平均成本价
     */
    @Column(name = "average_cost", nullable = false, precision = 19, scale = 4)
    @NotNull(message = "平均成本价不能为空")
    @DecimalMin(value = "0.0", message = "平均成本价不能为负数")
    private BigDecimal averageCost;

    /**
     * 当前市价
     */
    @Column(name = "current_price", precision = 19, scale = 4)
    @DecimalMin(value = "0.0", message = "当前市价不能为负数")
    private BigDecimal currentPrice;

    /**
     * 市值
     */
    @Column(name = "market_value", precision = 19, scale = 4)
    @DecimalMin(value = "0.0", message = "市值不能为负数")
    private BigDecimal marketValue;

    /**
     * 成本金额
     */
    @Column(name = "cost_amount", nullable = false, precision = 19, scale = 4)
    @NotNull(message = "成本金额不能为空")
    @DecimalMin(value = "0.0", message = "成本金额不能为负数")
    private BigDecimal costAmount;

    /**
     * 浮动盈亏
     */
    @Column(name = "unrealized_pnl", precision = 19, scale = 4)
    private BigDecimal unrealizedPnl;

    /**
     * 已实现盈亏
     */
    @Column(name = "realized_pnl", nullable = false, precision = 19, scale = 4)
    @NotNull(message = "已实现盈亏不能为空")
    private BigDecimal realizedPnl;

    /**
     * 持仓状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @NotNull(message = "持仓状态不能为空")
    private HoldingStatus status;

    /**
     * 购买日期
     */
    @Column(name = "purchase_date", nullable = false)
    @NotNull(message = "购买日期不能为空")
    private LocalDateTime purchaseDate;

    /**
     * 最后更新价格时间
     */
    @Column(name = "last_price_update")
    private LocalDateTime lastPriceUpdate;

    /**
     * 币种
     */
    @Column(name = "currency", nullable = false, length = 3)
    @NotBlank(message = "币种不能为空")
    @Size(min = 3, max = 3, message = "币种必须为3位字符")
    private String currency;

    /**
     * 备注
     */
    @Column(name = "remarks", length = 500)
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remarks;

    /**
     * 持仓状态枚举
     */
    public enum HoldingStatus {
        ACTIVE("持有中"),
        PARTIAL_SOLD("部分卖出"),
        SOLD("已卖出"),
        FROZEN("冻结"),
        EXPIRED("已到期");

        private final String description;

        HoldingStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 计算市值
     */
    public BigDecimal calculateMarketValue() {
        if (currentPrice != null && quantity != null) {
            return currentPrice.multiply(quantity);
        }
        return BigDecimal.ZERO;
    }

    /**
     * 计算浮动盈亏
     */
    public BigDecimal calculateUnrealizedPnl() {
        BigDecimal marketVal = calculateMarketValue();
        if (marketVal.compareTo(BigDecimal.ZERO) > 0 && costAmount != null) {
            return marketVal.subtract(costAmount);
        }
        return BigDecimal.ZERO;
    }

    /**
     * 计算收益率
     */
    public BigDecimal calculateReturnRate() {
        if (costAmount != null && costAmount.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal totalPnl = (unrealizedPnl != null ? unrealizedPnl : BigDecimal.ZERO)
                    .add(realizedPnl != null ? realizedPnl : BigDecimal.ZERO);
            return totalPnl.divide(costAmount, 4, BigDecimal.ROUND_HALF_UP);
        }
        return BigDecimal.ZERO;
    }

    /**
     * 检查是否有足够的可用数量
     */
    public boolean hasSufficientQuantity(BigDecimal requiredQuantity) {
        return availableQuantity.compareTo(requiredQuantity) >= 0;
    }

    /**
     * 检查持仓是否活跃
     */
    public boolean isActive() {
        return HoldingStatus.ACTIVE.equals(this.status);
    }

    /**
     * 更新市价和市值
     */
    public void updatePrice(BigDecimal newPrice) {
        this.currentPrice = newPrice;
        this.marketValue = calculateMarketValue();
        this.unrealizedPnl = calculateUnrealizedPnl();
        this.lastPriceUpdate = LocalDateTime.now();
    }
}