package com.citi.wmp.account.request;

import com.citi.wmp.account.entity.Account;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.*;

/**
 * 更新账户请求
 *
 * @author Wealth Management Platform Team
 */
@Data
@Schema(description = "更新账户请求")
public class UpdateAccountRequest {

    @Schema(description = "账户名称", example = "我的新投资账户")
    @Size(min = 2, max = 100, message = "账户名称长度必须在2-100个字符之间")
    private String accountName;

    @Schema(description = "账户状态", example = "ACTIVE")
    private Account.AccountStatus accountStatus;

    @Schema(description = "风险等级", example = "HIGH")
    private Account.RiskLevel riskLevel;

    @Schema(description = "账户描述", example = "更新后的账户描述")
    @Size(max = 500, message = "账户描述长度不能超过500个字符")
    private String description;

    @Schema(description = "是否设为默认账户", example = "true")
    private Boolean isDefault;

    @Schema(description = "更新原因", example = "用户主动修改")
    @Size(max = 200, message = "更新原因长度不能超过200个字符")
    private String updateReason;

    @Schema(description = "操作员ID", example = "2001")
    private Long operatorId;

    @Schema(description = "操作渠道", example = "WEB")
    @Size(max = 50, message = "操作渠道长度不能超过50个字符")
    private String operationChannel;

    @Schema(description = "备注")
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remarks;

    /**
     * 检查是否有任何字段需要更新
     */
    public boolean hasAnyUpdate() {
        return accountName != null ||
               accountStatus != null ||
               riskLevel != null ||
               description != null ||
               isDefault != null;
    }

    /**
     * 检查是否为状态变更
     */
    public boolean isStatusChange() {
        return accountStatus != null;
    }

    /**
     * 检查是否为风险等级变更
     */
    public boolean isRiskLevelChange() {
        return riskLevel != null;
    }

    /**
     * 检查是否为默认账户设置变更
     */
    public boolean isDefaultAccountChange() {
        return isDefault != null;
    }

    /**
     * 检查是否为敏感操作（需要额外验证）
     */
    public boolean isSensitiveOperation() {
        return isStatusChange() || isRiskLevelChange() || isDefaultAccountChange();
    }

    /**
     * 检查状态变更是否合法
     */
    public boolean isValidStatusChange(Account.AccountStatus currentStatus) {
        if (accountStatus == null || currentStatus == null) {
            return true;
        }

        // 已关闭的账户不能重新激活
        if (currentStatus == Account.AccountStatus.CLOSED) {
            return false;
        }

        // 冻结状态只能变为激活或关闭
        if (currentStatus == Account.AccountStatus.FROZEN) {
            return accountStatus == Account.AccountStatus.ACTIVE ||
                   accountStatus == Account.AccountStatus.CLOSED;
        }

        // 暂停状态只能变为激活或关闭
        if (currentStatus == Account.AccountStatus.SUSPENDED) {
            return accountStatus == Account.AccountStatus.ACTIVE ||
                   accountStatus == Account.AccountStatus.CLOSED;
        }

        return true;
    }

    /**
     * 检查风险等级变更是否合法
     */
    public boolean isValidRiskLevelChange(Account.AccountType accountType, Account.RiskLevel currentRiskLevel) {
        if (riskLevel == null || accountType == null) {
            return true;
        }

        // 现金账户只能是低风险
        if (accountType == Account.AccountType.CASH && riskLevel != Account.RiskLevel.LOW) {
            return false;
        }

        // 保证金账户不能是低风险
        if (accountType == Account.AccountType.MARGIN && riskLevel == Account.RiskLevel.LOW) {
            return false;
        }

        // 风险等级只能逐级调整（不能跨级）
        if (currentRiskLevel != null) {
            int currentLevel = currentRiskLevel.ordinal();
            int newLevel = riskLevel.ordinal();
            return Math.abs(currentLevel - newLevel) <= 1;
        }

        return true;
    }

    /**
     * 检查是否需要审批
     */
    public boolean requiresApproval() {
        // 状态变更为关闭、风险等级提升、设为默认账户需要审批
        return (accountStatus == Account.AccountStatus.CLOSED) ||
               (riskLevel != null && (riskLevel == Account.RiskLevel.HIGH || riskLevel == Account.RiskLevel.VERY_HIGH)) ||
               (isDefault != null && isDefault);
    }

    /**
     * 获取更新摘要
     */
    public String getUpdateSummary() {
        StringBuilder summary = new StringBuilder();
        
        if (accountName != null) {
            summary.append("账户名称; ");
        }
        if (accountStatus != null) {
            summary.append("账户状态; ");
        }
        if (riskLevel != null) {
            summary.append("风险等级; ");
        }
        if (description != null) {
            summary.append("账户描述; ");
        }
        if (isDefault != null) {
            summary.append("默认账户设置; ");
        }
        
        String result = summary.toString();
        return result.endsWith("; ") ? result.substring(0, result.length() - 2) : result;
    }

    /**
     * 获取操作类型描述
     */
    public String getOperationType() {
        if (isStatusChange()) {
            return "状态变更";
        } else if (isRiskLevelChange()) {
            return "风险等级调整";
        } else if (isDefaultAccountChange()) {
            return "默认账户设置";
        } else {
            return "信息更新";
        }
    }

    /**
     * 应用更新到账户实体
     */
    public void applyTo(Account account) {
        if (accountName != null) {
            account.setAccountName(accountName);
        }
        if (accountStatus != null) {
            account.setAccountStatus(accountStatus);
        }
        if (riskLevel != null) {
            account.setRiskLevel(riskLevel);
        }
        if (description != null) {
            account.setDescription(description);
        }
        if (isDefault != null) {
            account.setIsDefault(isDefault);
        }
    }
}