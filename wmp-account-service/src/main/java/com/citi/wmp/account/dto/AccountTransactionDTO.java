package com.citi.wmp.account.dto;

import com.citi.wmp.account.entity.AccountTransaction;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 账户交易记录数据传输对象
 *
 * @author Wealth Management Platform Team
 */
@Data
@Schema(description = "账户交易记录")
public class AccountTransactionDTO {

    @Schema(description = "交易ID")
    private Long id;

    @Schema(description = "账户ID")
    private Long accountId;

    @Schema(description = "交易流水号", example = "TXN202312010001")
    @NotBlank(message = "交易流水号不能为空")
    @Size(max = 64, message = "交易流水号长度不能超过64个字符")
    private String transactionNo;

    @Schema(description = "交易类型", example = "PURCHASE")
    @NotNull(message = "交易类型不能为空")
    private AccountTransaction.TransactionType transactionType;

    @Schema(description = "交易状态", example = "SUCCESS")
    @NotNull(message = "交易状态不能为空")
    private AccountTransaction.TransactionStatus status;

    @Schema(description = "产品ID", example = "1001")
    private Long productId;

    @Schema(description = "产品代码", example = "FUND001")
    @Size(max = 32, message = "产品代码长度不能超过32个字符")
    private String productCode;

    @Schema(description = "产品名称", example = "稳健增长混合型基金")
    @Size(max = 200, message = "产品名称长度不能超过200个字符")
    private String productName;

    @Schema(description = "订单ID", example = "2001")
    private Long orderId;

    @Schema(description = "交易数量", example = "1000.0000")
    @DecimalMin(value = "0.0", message = "交易数量不能为负数")
    private BigDecimal quantity;

    @Schema(description = "交易价格", example = "1.2500")
    @DecimalMin(value = "0.0", message = "交易价格不能为负数")
    private BigDecimal price;

    @Schema(description = "交易金额", example = "1250.0000")
    @NotNull(message = "交易金额不能为空")
    private BigDecimal amount;

    @Schema(description = "手续费", example = "12.50")
    @NotNull(message = "手续费不能为空")
    @DecimalMin(value = "0.0", message = "手续费不能为负数")
    private BigDecimal fee;

    @Schema(description = "实际金额", example = "-1262.50")
    @NotNull(message = "实际金额不能为空")
    private BigDecimal netAmount;

    @Schema(description = "交易前余额", example = "10000.00")
    @NotNull(message = "交易前余额不能为空")
    @DecimalMin(value = "0.0", message = "交易前余额不能为负数")
    private BigDecimal balanceBefore;

    @Schema(description = "交易后余额", example = "8737.50")
    @NotNull(message = "交易后余额不能为空")
    @DecimalMin(value = "0.0", message = "交易后余额不能为负数")
    private BigDecimal balanceAfter;

    @Schema(description = "币种", example = "CNY")
    @NotBlank(message = "币种不能为空")
    @Size(min = 3, max = 3, message = "币种必须为3位字符")
    private String currency;

    @Schema(description = "交易日期")
    @NotNull(message = "交易日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime transactionDate;

    @Schema(description = "结算日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime settlementDate;

    @Schema(description = "交易渠道", example = "WEB")
    @Size(max = 50, message = "交易渠道长度不能超过50个字符")
    private String channel;

    @Schema(description = "交易描述", example = "申购稳健增长混合型基金")
    @Size(max = 500, message = "交易描述长度不能超过500个字符")
    private String description;

    @Schema(description = "备注")
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remarks;

    @Schema(description = "关联交易ID")
    private Long relatedTransactionId;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    // 扩展字段
    @Schema(description = "账户名称")
    private String accountName;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户名称")
    private String userName;

    @Schema(description = "交易类型描述")
    private String transactionTypeDesc;

    @Schema(description = "交易状态描述")
    private String statusDesc;

    @Schema(description = "是否可撤销")
    private Boolean cancellable;

    @Schema(description = "处理时长（秒）")
    private Long processingDuration;

    /**
     * 交易统计信息
     */
    @Data
    @Schema(description = "交易统计信息")
    public static class TransactionStats {
        @Schema(description = "总交易次数")
        private Long totalCount;
        
        @Schema(description = "成功交易次数")
        private Long successCount;
        
        @Schema(description = "失败交易次数")
        private Long failedCount;
        
        @Schema(description = "总交易金额")
        private BigDecimal totalAmount;
        
        @Schema(description = "总手续费")
        private BigDecimal totalFee;
        
        @Schema(description = "平均交易金额")
        private BigDecimal averageAmount;
        
        @Schema(description = "最大单笔交易金额")
        private BigDecimal maxAmount;
        
        @Schema(description = "成功率")
        private BigDecimal successRate;
    }

    /**
     * 交易趋势分析
     */
    @Data
    @Schema(description = "交易趋势分析")
    public static class TransactionTrend {
        @Schema(description = "时间周期")
        private String period;
        
        @Schema(description = "交易次数")
        private Long count;
        
        @Schema(description = "交易金额")
        private BigDecimal amount;
        
        @Schema(description = "环比增长率")
        private BigDecimal growthRate;
    }

    /**
     * 交易风险指标
     */
    @Data
    @Schema(description = "交易风险指标")
    public static class RiskIndicator {
        @Schema(description = "大额交易标识")
        private Boolean isLargeTransaction;
        
        @Schema(description = "频繁交易标识")
        private Boolean isFrequentTrading;
        
        @Schema(description = "异常时间交易标识")
        private Boolean isOffHourTrading;
        
        @Schema(description = "风险评分")
        private Integer riskScore;
        
        @Schema(description = "风险等级")
        private String riskLevel;
    }

    /**
     * 检查是否为资金流入交易
     */
    public boolean isInflow() {
        return transactionType != null && transactionType.isInflow();
    }

    /**
     * 检查是否为资金流出交易
     */
    public boolean isOutflow() {
        return transactionType != null && transactionType.isOutflow();
    }

    /**
     * 检查交易是否成功
     */
    public boolean isSuccessful() {
        return status != null && status.isSuccessful();
    }

    /**
     * 检查交易是否为最终状态
     */
    public boolean isFinalStatus() {
        return status != null && status.isFinalStatus();
    }

    /**
     * 检查是否可以撤销
     */
    public boolean isCancellable() {
        return status != null && 
               (status == AccountTransaction.TransactionStatus.PENDING || 
                status == AccountTransaction.TransactionStatus.PROCESSING);
    }

    /**
     * 计算处理时长
     */
    public Long calculateProcessingDuration() {
        if (createdAt != null && updatedAt != null && isFinalStatus()) {
            return java.time.Duration.between(createdAt, updatedAt).getSeconds();
        }
        return null;
    }

    /**
     * 获取交易类型描述
     */
    public String getTransactionTypeDescription() {
        return transactionType != null ? transactionType.getDescription() : "";
    }

    /**
     * 获取交易状态描述
     */
    public String getStatusDescription() {
        return status != null ? status.getDescription() : "";
    }

    /**
     * 检查是否为大额交易
     */
    public boolean isLargeTransaction(BigDecimal threshold) {
        return amount != null && amount.abs().compareTo(threshold) > 0;
    }

    /**
     * 检查是否为当日交易
     */
    public boolean isTodayTransaction() {
        if (transactionDate != null) {
            return transactionDate.toLocalDate().equals(LocalDateTime.now().toLocalDate());
        }
        return false;
    }

    /**
     * 检查是否为本月交易
     */
    public boolean isCurrentMonthTransaction() {
        if (transactionDate != null) {
            LocalDateTime now = LocalDateTime.now();
            return transactionDate.getYear() == now.getYear() && 
                   transactionDate.getMonthValue() == now.getMonthValue();
        }
        return false;
    }

    /**
     * 计算实际金额
     */
    public BigDecimal calculateNetAmount() {
        BigDecimal baseAmount = amount != null ? amount : BigDecimal.ZERO;
        BigDecimal feeAmount = fee != null ? fee : BigDecimal.ZERO;
        
        if (isOutflow()) {
            return baseAmount.add(feeAmount).negate();
        } else {
            return baseAmount.subtract(feeAmount);
        }
    }

    /**
     * 获取交易影响（余额变化）
     */
    public BigDecimal getBalanceImpact() {
        if (balanceBefore != null && balanceAfter != null) {
            return balanceAfter.subtract(balanceBefore);
        }
        return BigDecimal.ZERO;
    }
}