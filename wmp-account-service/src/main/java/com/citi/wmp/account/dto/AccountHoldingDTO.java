package com.citi.wmp.account.dto;

import com.citi.wmp.account.entity.AccountHolding;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 账户持仓数据传输对象
 *
 * @author Wealth Management Platform Team
 */
@Data
@Schema(description = "账户持仓信息")
public class AccountHoldingDTO {

    @Schema(description = "持仓ID")
    private Long id;

    @Schema(description = "账户ID")
    private Long accountId;

    @Schema(description = "产品ID", example = "1001")
    @NotNull(message = "产品ID不能为空")
    private Long productId;

    @Schema(description = "产品代码", example = "FUND001")
    @NotBlank(message = "产品代码不能为空")
    @Size(max = 32, message = "产品代码长度不能超过32个字符")
    private String productCode;

    @Schema(description = "产品名称", example = "稳健增长混合型基金")
    @NotBlank(message = "产品名称不能为空")
    @Size(max = 200, message = "产品名称长度不能超过200个字符")
    private String productName;

    @Schema(description = "持仓数量", example = "1000.0000")
    @NotNull(message = "持仓数量不能为空")
    @DecimalMin(value = "0.0", message = "持仓数量不能为负数")
    private BigDecimal quantity;

    @Schema(description = "可用数量", example = "800.0000")
    @NotNull(message = "可用数量不能为空")
    @DecimalMin(value = "0.0", message = "可用数量不能为负数")
    private BigDecimal availableQuantity;

    @Schema(description = "冻结数量", example = "200.0000")
    @NotNull(message = "冻结数量不能为空")
    @DecimalMin(value = "0.0", message = "冻结数量不能为负数")
    private BigDecimal frozenQuantity;

    @Schema(description = "平均成本价", example = "1.2500")
    @NotNull(message = "平均成本价不能为空")
    @DecimalMin(value = "0.0", message = "平均成本价不能为负数")
    private BigDecimal averageCost;

    @Schema(description = "当前市价", example = "1.3200")
    @DecimalMin(value = "0.0", message = "当前市价不能为负数")
    private BigDecimal currentPrice;

    @Schema(description = "市值", example = "1320.0000")
    @DecimalMin(value = "0.0", message = "市值不能为负数")
    private BigDecimal marketValue;

    @Schema(description = "成本金额", example = "1250.0000")
    @NotNull(message = "成本金额不能为空")
    @DecimalMin(value = "0.0", message = "成本金额不能为负数")
    private BigDecimal costAmount;

    @Schema(description = "浮动盈亏", example = "70.0000")
    private BigDecimal unrealizedPnl;

    @Schema(description = "已实现盈亏", example = "0.0000")
    @NotNull(message = "已实现盈亏不能为空")
    private BigDecimal realizedPnl;

    @Schema(description = "持仓状态", example = "ACTIVE")
    @NotNull(message = "持仓状态不能为空")
    private AccountHolding.HoldingStatus status;

    @Schema(description = "购买日期")
    @NotNull(message = "购买日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime purchaseDate;

    @Schema(description = "最后更新价格时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastPriceUpdate;

    @Schema(description = "币种", example = "CNY")
    @NotBlank(message = "币种不能为空")
    @Size(min = 3, max = 3, message = "币种必须为3位字符")
    private String currency;

    @Schema(description = "备注")
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remarks;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    // 计算字段
    @Schema(description = "总盈亏")
    private BigDecimal totalPnl;

    @Schema(description = "收益率")
    private BigDecimal returnRate;

    @Schema(description = "持仓天数")
    private Long holdingDays;

    @Schema(description = "年化收益率")
    private BigDecimal annualizedReturn;

    @Schema(description = "持仓权重")
    private BigDecimal weight;

    /**
     * 持仓统计信息
     */
    @Data
    @Schema(description = "持仓统计信息")
    public static class HoldingStats {
        @Schema(description = "总持仓数量")
        private Integer totalHoldings;
        
        @Schema(description = "总市值")
        private BigDecimal totalMarketValue;
        
        @Schema(description = "总成本")
        private BigDecimal totalCost;
        
        @Schema(description = "总盈亏")
        private BigDecimal totalPnl;
        
        @Schema(description = "平均收益率")
        private BigDecimal averageReturn;
        
        @Schema(description = "盈利持仓数")
        private Integer profitableCount;
        
        @Schema(description = "亏损持仓数")
        private Integer lossCount;
    }

    /**
     * 持仓分析
     */
    @Data
    @Schema(description = "持仓分析")
    public static class HoldingAnalysis {
        @Schema(description = "风险评级")
        private String riskRating;
        
        @Schema(description = "流动性评级")
        private String liquidityRating;
        
        @Schema(description = "建议操作")
        private String recommendation;
        
        @Schema(description = "止损价")
        private BigDecimal stopLossPrice;
        
        @Schema(description = "止盈价")
        private BigDecimal takeProfitPrice;
    }

    /**
     * 计算总盈亏
     */
    public BigDecimal calculateTotalPnl() {
        BigDecimal unrealized = unrealizedPnl != null ? unrealizedPnl : BigDecimal.ZERO;
        BigDecimal realized = realizedPnl != null ? realizedPnl : BigDecimal.ZERO;
        return unrealized.add(realized);
    }

    /**
     * 计算收益率
     */
    public BigDecimal calculateReturnRate() {
        if (costAmount != null && costAmount.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal totalPnlValue = calculateTotalPnl();
            return totalPnlValue.divide(costAmount, 4, BigDecimal.ROUND_HALF_UP);
        }
        return BigDecimal.ZERO;
    }

    /**
     * 计算年化收益率
     */
    public BigDecimal calculateAnnualizedReturn() {
        if (purchaseDate != null && costAmount != null && costAmount.compareTo(BigDecimal.ZERO) > 0) {
            long days = java.time.temporal.ChronoUnit.DAYS.between(purchaseDate.toLocalDate(), LocalDateTime.now().toLocalDate());
            if (days > 0) {
                BigDecimal returnRate = calculateReturnRate();
                BigDecimal annualFactor = BigDecimal.valueOf(365.0 / days);
                return returnRate.multiply(annualFactor);
            }
        }
        return BigDecimal.ZERO;
    }

    /**
     * 计算持仓天数
     */
    public Long calculateHoldingDays() {
        if (purchaseDate != null) {
            return java.time.temporal.ChronoUnit.DAYS.between(purchaseDate.toLocalDate(), LocalDateTime.now().toLocalDate());
        }
        return 0L;
    }

    /**
     * 检查是否有足够的可用数量
     */
    public boolean hasSufficientQuantity(BigDecimal requiredQuantity) {
        return availableQuantity != null && availableQuantity.compareTo(requiredQuantity) >= 0;
    }

    /**
     * 检查持仓是否活跃
     */
    public boolean isActive() {
        return AccountHolding.HoldingStatus.ACTIVE.equals(this.status);
    }

    /**
     * 检查是否盈利
     */
    public boolean isProfitable() {
        BigDecimal totalPnlValue = calculateTotalPnl();
        return totalPnlValue.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * 检查是否需要更新价格
     */
    public boolean needsPriceUpdate() {
        if (lastPriceUpdate == null) {
            return true;
        }
        // 如果超过1小时未更新价格，则需要更新
        return lastPriceUpdate.isBefore(LocalDateTime.now().minusHours(1));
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
}