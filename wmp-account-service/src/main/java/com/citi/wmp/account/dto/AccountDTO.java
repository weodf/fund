package com.citi.wmp.account.dto;

import com.citi.wmp.account.entity.Account;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 账户数据传输对象
 *
 * @author Wealth Management Platform Team
 */
@Data
@Schema(description = "账户信息")
public class AccountDTO {

    @Schema(description = "账户ID")
    private Long id;

    @Schema(description = "账户编号", example = "ACC202312010001")
    @NotBlank(message = "账户编号不能为空")
    @Size(max = 32, message = "账户编号长度不能超过32个字符")
    private String accountNumber;

    @Schema(description = "用户ID", example = "1001")
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @Schema(description = "账户名称", example = "张三的投资账户")
    @NotBlank(message = "账户名称不能为空")
    @Size(max = 100, message = "账户名称长度不能超过100个字符")
    private String accountName;

    @Schema(description = "账户类型", example = "INVESTMENT")
    @NotNull(message = "账户类型不能为空")
    private Account.AccountType accountType;

    @Schema(description = "账户状态", example = "ACTIVE")
    @NotNull(message = "账户状态不能为空")
    private Account.AccountStatus status;

    @Schema(description = "账户余额", example = "100000.00")
    @NotNull(message = "账户余额不能为空")
    @DecimalMin(value = "0.0", message = "账户余额不能为负数")
    private BigDecimal balance;

    @Schema(description = "可用余额", example = "95000.00")
    @NotNull(message = "可用余额不能为空")
    @DecimalMin(value = "0.0", message = "可用余额不能为负数")
    private BigDecimal availableBalance;

    @Schema(description = "冻结金额", example = "5000.00")
    @NotNull(message = "冻结金额不能为空")
    @DecimalMin(value = "0.0", message = "冻结金额不能为负数")
    private BigDecimal frozenAmount;

    @Schema(description = "币种", example = "CNY")
    @NotBlank(message = "币种不能为空")
    @Size(min = 3, max = 3, message = "币种必须为3位字符")
    private String currency;

    @Schema(description = "风险等级", example = "MODERATE")
    @NotNull(message = "风险等级不能为空")
    private Account.RiskLevel riskLevel;

    @Schema(description = "开户时间")
    @NotNull(message = "开户时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime openedAt;

    @Schema(description = "关闭时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime closedAt;

    @Schema(description = "最后交易时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastTransactionAt;

    @Schema(description = "账户描述")
    @Size(max = 500, message = "账户描述长度不能超过500个字符")
    private String description;

    @Schema(description = "是否为默认账户")
    @NotNull(message = "是否为默认账户不能为空")
    private Boolean isDefault;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    @Schema(description = "持仓列表")
    private List<AccountHoldingDTO> holdings;

    @Schema(description = "最近交易记录")
    private List<AccountTransactionDTO> recentTransactions;

    // 计算字段
    @Schema(description = "总资产")
    private BigDecimal totalAssets;

    @Schema(description = "持仓市值")
    private BigDecimal holdingMarketValue;

    @Schema(description = "总盈亏")
    private BigDecimal totalPnl;

    @Schema(description = "收益率")
    private BigDecimal returnRate;

    @Schema(description = "持仓数量")
    private Integer holdingCount;

    @Schema(description = "交易次数")
    private Long transactionCount;

    /**
     * 账户类型描述信息
     */
    @Data
    @Schema(description = "账户类型信息")
    public static class AccountTypeInfo {
        @Schema(description = "类型代码")
        private String code;
        
        @Schema(description = "类型名称")
        private String name;
        
        @Schema(description = "类型描述")
        private String description;
    }

    /**
     * 账户状态描述信息
     */
    @Data
    @Schema(description = "账户状态信息")
    public static class AccountStatusInfo {
        @Schema(description = "状态代码")
        private String code;
        
        @Schema(description = "状态名称")
        private String name;
        
        @Schema(description = "状态描述")
        private String description;
    }

    /**
     * 风险等级描述信息
     */
    @Data
    @Schema(description = "风险等级信息")
    public static class RiskLevelInfo {
        @Schema(description = "等级代码")
        private String code;
        
        @Schema(description = "等级名称")
        private String name;
        
        @Schema(description = "等级描述")
        private String description;
    }

    /**
     * 账户统计信息
     */
    @Data
    @Schema(description = "账户统计信息")
    public static class AccountStats {
        @Schema(description = "总资产")
        private BigDecimal totalAssets;
        
        @Schema(description = "现金余额")
        private BigDecimal cashBalance;
        
        @Schema(description = "持仓市值")
        private BigDecimal holdingValue;
        
        @Schema(description = "总盈亏")
        private BigDecimal totalPnl;
        
        @Schema(description = "收益率")
        private BigDecimal returnRate;
        
        @Schema(description = "持仓数量")
        private Integer holdingCount;
        
        @Schema(description = "今日交易次数")
        private Long todayTransactionCount;
        
        @Schema(description = "本月交易次数")
        private Long monthlyTransactionCount;
    }

    /**
     * 账户资产分布
     */
    @Data
    @Schema(description = "账户资产分布")
    public static class AssetDistribution {
        @Schema(description = "现金比例")
        private BigDecimal cashRatio;
        
        @Schema(description = "股票比例")
        private BigDecimal stockRatio;
        
        @Schema(description = "基金比例")
        private BigDecimal fundRatio;
        
        @Schema(description = "债券比例")
        private BigDecimal bondRatio;
        
        @Schema(description = "其他比例")
        private BigDecimal otherRatio;
    }

    /**
     * 检查账户是否可用
     */
    public boolean isAvailable() {
        return Account.AccountStatus.ACTIVE.equals(this.status);
    }

    /**
     * 检查账户是否被冻结
     */
    public boolean isFrozen() {
        return Account.AccountStatus.FROZEN.equals(this.status);
    }

    /**
     * 检查账户是否已关闭
     */
    public boolean isClosed() {
        return Account.AccountStatus.CLOSED.equals(this.status);
    }

    /**
     * 检查余额是否充足
     */
    public boolean hasSufficientBalance(BigDecimal amount) {
        return availableBalance != null && availableBalance.compareTo(amount) >= 0;
    }

    /**
     * 计算资产利用率
     */
    public BigDecimal calculateAssetUtilization() {
        if (balance != null && balance.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal usedAmount = balance.subtract(availableBalance != null ? availableBalance : BigDecimal.ZERO);
            return usedAmount.divide(balance, 4, BigDecimal.ROUND_HALF_UP);
        }
        return BigDecimal.ZERO;
    }
}