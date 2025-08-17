package com.citi.wmp.trading.dto;

import com.citi.wmp.trading.model.Position.PositionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 持仓DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PositionDTO {

    /**
     * 持仓ID
     */
    private String id;

    /**
     * 账户ID
     */
    private String accountId;

    /**
     * 产品ID
     */
    private String productId;

    /**
     * 产品名称
     */
    private String productName;

    /**
     * 持仓数量
     */
    private BigDecimal quantity;

    /**
     * 平均成本
     */
    private BigDecimal averageCost;

    /**
     * 市场价格
     */
    private BigDecimal marketPrice;

    /**
     * 市值
     */
    private BigDecimal marketValue;

    /**
     * 未实现盈亏
     */
    private BigDecimal unrealizedPnL;

    /**
     * 已实现盈亏
     */
    private BigDecimal realizedPnL;

    /**
     * 币种
     */
    private String currency;

    /**
     * 冻结数量
     */
    private BigDecimal lockQuantity;

    /**
     * 可用数量
     */
    private BigDecimal availableQuantity;

    /**
     * 最后交易时间
     */
    private LocalDateTime lastTradeTime;

    /**
     * 最后估值时间
     */
    private LocalDateTime lastValuationTime;

    /**
     * 风险等级
     */
    private String riskLevel;

    /**
     * 风险分数
     */
    private Integer riskScore;

    /**
     * 持仓状态
     */
    private PositionStatus status;

    /**
     * 收益率
     */
    private BigDecimal returnRate;

    /**
     * 持仓占比
     */
    private BigDecimal positionRatio;

    /**
     * 计算收益率
     */
    public void calculateReturnRate() {
        if (marketValue != null && averageCost != null && quantity != null
                && averageCost.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal cost = averageCost.multiply(quantity);
            returnRate = marketValue.subtract(cost).divide(cost, 4, BigDecimal.ROUND_HALF_UP);
        }
    }

    /**
     * 计算持仓占比
     *
     * @param totalValue 总市值
     */
    public void calculatePositionRatio(BigDecimal totalValue) {
        if (marketValue != null && totalValue != null
                && totalValue.compareTo(BigDecimal.ZERO) > 0) {
            positionRatio = marketValue.divide(totalValue, 4, BigDecimal.ROUND_HALF_UP);
        }
    }
}