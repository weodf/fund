package com.citi.wmp.account.request;

import com.citi.wmp.account.entity.Account;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.*;
import java.math.BigDecimal;

/**
 * 创建账户请求
 *
 * @author Wealth Management Platform Team
 */
@Data
@Schema(description = "创建账户请求")
public class CreateAccountRequest {

    @Schema(description = "用户ID", example = "1001", required = true)
    @NotNull(message = "用户ID不能为空")
    @Positive(message = "用户ID必须为正数")
    private Long userId;

    @Schema(description = "账户名称", example = "我的投资账户", required = true)
    @NotBlank(message = "账户名称不能为空")
    @Size(min = 2, max = 100, message = "账户名称长度必须在2-100个字符之间")
    private String accountName;

    @Schema(description = "账户类型", example = "INVESTMENT", required = true)
    @NotNull(message = "账户类型不能为空")
    private Account.AccountType accountType;

    @Schema(description = "初始余额", example = "10000.00")
    @DecimalMin(value = "0.0", message = "初始余额不能为负数")
    @Digits(integer = 15, fraction = 4, message = "初始余额格式不正确")
    private BigDecimal initialBalance = BigDecimal.ZERO;

    @Schema(description = "币种", example = "CNY", required = true)
    @NotBlank(message = "币种不能为空")
    @Size(min = 3, max = 3, message = "币种必须为3位字符")
    @Pattern(regexp = "^[A-Z]{3}$", message = "币种格式不正确")
    private String currency;

    @Schema(description = "风险等级", example = "MEDIUM")
    private Account.RiskLevel riskLevel = Account.RiskLevel.MEDIUM;

    @Schema(description = "账户描述", example = "用于投资理财产品的专用账户")
    @Size(max = 500, message = "账户描述长度不能超过500个字符")
    private String description;

    @Schema(description = "是否设为默认账户", example = "false")
    private Boolean isDefault = false;

    @Schema(description = "开户渠道", example = "WEB")
    @Size(max = 50, message = "开户渠道长度不能超过50个字符")
    private String openChannel;

    @Schema(description = "开户IP地址", example = "192.168.1.100")
    @Size(max = 45, message = "IP地址长度不能超过45个字符")
    private String openIpAddress;

    @Schema(description = "开户设备信息", example = "Chrome/120.0 Windows 10")
    @Size(max = 200, message = "设备信息长度不能超过200个字符")
    private String deviceInfo;

    @Schema(description = "备注")
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remarks;

    /**
     * 验证账户类型和风险等级的匹配性
     */
    public boolean isValidTypeRiskCombination() {
        if (accountType == null || riskLevel == null) {
            return false;
        }
        
        // 现金账户只能是低风险
        if (accountType == Account.AccountType.CASH && riskLevel != Account.RiskLevel.LOW) {
            return false;
        }
        
        // 保证金账户不能是低风险
        if (accountType == Account.AccountType.MARGIN && riskLevel == Account.RiskLevel.LOW) {
            return false;
        }
        
        return true;
    }

    /**
     * 检查初始余额是否合理
     */
    public boolean isValidInitialBalance() {
        if (initialBalance == null) {
            return true; // 允许为空，默认为0
        }
        
        // 检查是否超过最大限额（例如：1000万）
        BigDecimal maxBalance = new BigDecimal("10000000.00");
        return initialBalance.compareTo(maxBalance) <= 0;
    }

    /**
     * 检查币种是否支持
     */
    public boolean isSupportedCurrency() {
        if (currency == null || currency.trim().isEmpty()) {
            return false;
        }
        
        // 支持的币种列表
        String[] supportedCurrencies = {"CNY", "USD", "EUR", "JPY", "GBP", "HKD"};
        for (String supported : supportedCurrencies) {
            if (supported.equals(currency.toUpperCase())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取账户类型描述
     */
    public String getAccountTypeDescription() {
        return accountType != null ? accountType.getDescription() : "";
    }

    /**
     * 获取风险等级描述
     */
    public String getRiskLevelDescription() {
        return riskLevel != null ? riskLevel.getDescription() : "";
    }

    /**
     * 检查是否为高风险账户
     */
    public boolean isHighRiskAccount() {
        return riskLevel == Account.RiskLevel.HIGH || riskLevel == Account.RiskLevel.VERY_HIGH;
    }

    /**
     * 检查是否需要额外审批
     */
    public boolean requiresApproval() {
        // 高风险账户或大额初始余额需要审批
        BigDecimal approvalThreshold = new BigDecimal("100000.00");
        return isHighRiskAccount() || 
               (initialBalance != null && initialBalance.compareTo(approvalThreshold) > 0);
    }

    /**
     * 生成账户编号前缀
     */
    public String generateAccountNumberPrefix() {
        if (accountType == null) {
            return "ACC";
        }
        
        switch (accountType) {
            case CASH:
                return "CASH";
            case INVESTMENT:
                return "INV";
            case MARGIN:
                return "MAR";
            case SAVINGS:
                return "SAV";
            default:
                return "ACC";
        }
    }

    /**
     * 转换为Account实体
     */
    public Account toEntity() {
        Account account = new Account();
        account.setUserId(this.userId);
        account.setAccountName(this.accountName);
        account.setAccountType(this.accountType);
        account.setAccountStatus(Account.AccountStatus.ACTIVE);
        account.setBalance(this.initialBalance != null ? this.initialBalance : BigDecimal.ZERO);
        account.setAvailableBalance(this.initialBalance != null ? this.initialBalance : BigDecimal.ZERO);
        account.setFrozenAmount(BigDecimal.ZERO);
        account.setCurrency(this.currency);
        account.setRiskLevel(this.riskLevel != null ? this.riskLevel : Account.RiskLevel.MEDIUM);
        account.setDescription(this.description);
        account.setIsDefault(this.isDefault != null ? this.isDefault : false);
        return account;
    }
}