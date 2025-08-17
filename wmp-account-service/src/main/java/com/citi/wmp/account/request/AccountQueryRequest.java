package com.citi.wmp.account.request;

import com.citi.wmp.account.entity.Account;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 账户查询请求
 *
 * @author Wealth Management Platform Team
 */
@Data
@Schema(description = "账户查询请求")
public class AccountQueryRequest {

    @Schema(description = "账户ID", example = "1001")
    @Positive(message = "账户ID必须为正数")
    private Long accountId;

    @Schema(description = "账户编号", example = "ACC202312010001")
    @Size(max = 32, message = "账户编号长度不能超过32个字符")
    private String accountNumber;

    @Schema(description = "用户ID", example = "2001")
    @Positive(message = "用户ID必须为正数")
    private Long userId;

    @Schema(description = "用户ID列表")
    @Size(max = 100, message = "用户ID列表不能超过100个")
    private List<Long> userIds;

    @Schema(description = "账户名称（模糊查询）", example = "投资")
    @Size(max = 100, message = "账户名称长度不能超过100个字符")
    private String accountName;

    @Schema(description = "账户类型", example = "INVESTMENT")
    private Account.AccountType accountType;

    @Schema(description = "账户类型列表")
    private List<Account.AccountType> accountTypes;

    @Schema(description = "账户状态", example = "ACTIVE")
    private Account.AccountStatus accountStatus;

    @Schema(description = "账户状态列表")
    private List<Account.AccountStatus> accountStatuses;

    @Schema(description = "风险等级", example = "MEDIUM")
    private Account.RiskLevel riskLevel;

    @Schema(description = "风险等级列表")
    private List<Account.RiskLevel> riskLevels;

    @Schema(description = "币种", example = "CNY")
    @Size(min = 3, max = 3, message = "币种必须为3位字符")
    private String currency;

    @Schema(description = "币种列表")
    private List<String> currencies;

    @Schema(description = "最小余额", example = "1000.00")
    @DecimalMin(value = "0.0", message = "最小余额不能为负数")
    private BigDecimal minBalance;

    @Schema(description = "最大余额", example = "100000.00")
    @DecimalMin(value = "0.0", message = "最大余额不能为负数")
    private BigDecimal maxBalance;

    @Schema(description = "最小可用余额", example = "500.00")
    @DecimalMin(value = "0.0", message = "最小可用余额不能为负数")
    private BigDecimal minAvailableBalance;

    @Schema(description = "最大可用余额", example = "50000.00")
    @DecimalMin(value = "0.0", message = "最大可用余额不能为负数")
    private BigDecimal maxAvailableBalance;

    @Schema(description = "是否有冻结金额", example = "true")
    private Boolean hasFrozenAmount;

    @Schema(description = "是否为默认账户", example = "false")
    private Boolean isDefault;

    @Schema(description = "开户开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime openTimeStart;

    @Schema(description = "开户结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime openTimeEnd;

    @Schema(description = "关闭开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime closeTimeStart;

    @Schema(description = "关闭结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime closeTimeEnd;

    @Schema(description = "最后交易开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastTransactionTimeStart;

    @Schema(description = "最后交易结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastTransactionTimeEnd;

    @Schema(description = "创建开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAtStart;

    @Schema(description = "创建结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAtEnd;

    @Schema(description = "更新开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAtStart;

    @Schema(description = "更新结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAtEnd;

    @Schema(description = "描述关键词（模糊查询）", example = "投资")
    @Size(max = 500, message = "描述关键词长度不能超过500个字符")
    private String descriptionKeyword;

    @Schema(description = "是否包含已删除记录", example = "false")
    private Boolean includeDeleted = false;

    @Schema(description = "排序字段", example = "createdAt")
    @Size(max = 50, message = "排序字段长度不能超过50个字符")
    private String sortBy = "createdAt";

    @Schema(description = "排序方向", example = "DESC")
    @Pattern(regexp = "^(ASC|DESC)$", message = "排序方向只能是ASC或DESC")
    private String sortDirection = "DESC";

    @Schema(description = "页码", example = "1")
    @Min(value = 1, message = "页码必须大于0")
    private Integer page = 1;

    @Schema(description = "每页大小", example = "20")
    @Min(value = 1, message = "每页大小必须大于0")
    @Max(value = 100, message = "每页大小不能超过100")
    private Integer size = 20;

    // 扩展查询条件
    @Schema(description = "是否查询活跃账户（有余额或近期有交易）", example = "true")
    private Boolean activeOnly;

    @Schema(description = "是否查询休眠账户（长期无交易）", example = "false")
    private Boolean dormantOnly;

    @Schema(description = "休眠天数阈值", example = "90")
    @Min(value = 1, message = "休眠天数阈值必须大于0")
    private Integer dormantDays = 90;

    @Schema(description = "是否查询高风险账户", example = "false")
    private Boolean highRiskOnly;

    @Schema(description = "是否查询有持仓的账户", example = "true")
    private Boolean withHoldings;

    @Schema(description = "是否查询有待处理交易的账户", example = "false")
    private Boolean withPendingTransactions;

    @Schema(description = "统计信息类型")
    private List<String> statsTypes;

    /**
     * 检查是否有查询条件
     */
    public boolean hasQueryConditions() {
        return accountId != null ||
               accountNumber != null ||
               userId != null ||
               (userIds != null && !userIds.isEmpty()) ||
               accountName != null ||
               accountType != null ||
               (accountTypes != null && !accountTypes.isEmpty()) ||
               accountStatus != null ||
               (accountStatuses != null && !accountStatuses.isEmpty()) ||
               riskLevel != null ||
               (riskLevels != null && !riskLevels.isEmpty()) ||
               currency != null ||
               (currencies != null && !currencies.isEmpty()) ||
               minBalance != null ||
               maxBalance != null ||
               minAvailableBalance != null ||
               maxAvailableBalance != null ||
               hasFrozenAmount != null ||
               isDefault != null ||
               openTimeStart != null ||
               openTimeEnd != null ||
               closeTimeStart != null ||
               closeTimeEnd != null ||
               lastTransactionTimeStart != null ||
               lastTransactionTimeEnd != null ||
               createdAtStart != null ||
               createdAtEnd != null ||
               updatedAtStart != null ||
               updatedAtEnd != null ||
               descriptionKeyword != null ||
               activeOnly != null ||
               dormantOnly != null ||
               highRiskOnly != null ||
               withHoldings != null ||
               withPendingTransactions != null;
    }

    /**
     * 检查时间范围是否有效
     */
    public boolean isValidTimeRange() {
        return isValidTimeRange(openTimeStart, openTimeEnd) &&
               isValidTimeRange(closeTimeStart, closeTimeEnd) &&
               isValidTimeRange(lastTransactionTimeStart, lastTransactionTimeEnd) &&
               isValidTimeRange(createdAtStart, createdAtEnd) &&
               isValidTimeRange(updatedAtStart, updatedAtEnd);
    }

    private boolean isValidTimeRange(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            return true;
        }
        return !start.isAfter(end);
    }

    /**
     * 检查余额范围是否有效
     */
    public boolean isValidBalanceRange() {
        return isValidAmountRange(minBalance, maxBalance) &&
               isValidAmountRange(minAvailableBalance, maxAvailableBalance);
    }

    private boolean isValidAmountRange(BigDecimal min, BigDecimal max) {
        if (min == null || max == null) {
            return true;
        }
        return min.compareTo(max) <= 0;
    }

    /**
     * 检查是否为精确查询（通过ID或编号）
     */
    public boolean isExactQuery() {
        return accountId != null || accountNumber != null;
    }

    /**
     * 检查是否为复杂查询
     */
    public boolean isComplexQuery() {
        int conditionCount = 0;
        if (accountName != null) conditionCount++;
        if (accountType != null || (accountTypes != null && !accountTypes.isEmpty())) conditionCount++;
        if (accountStatus != null || (accountStatuses != null && !accountStatuses.isEmpty())) conditionCount++;
        if (riskLevel != null || (riskLevels != null && !riskLevels.isEmpty())) conditionCount++;
        if (minBalance != null || maxBalance != null) conditionCount++;
        if (openTimeStart != null || openTimeEnd != null) conditionCount++;
        
        return conditionCount >= 3;
    }

    /**
     * 获取排序字段和方向
     */
    public String getOrderBy() {
        return sortBy + " " + sortDirection;
    }

    /**
     * 获取分页偏移量
     */
    public int getOffset() {
        return (page - 1) * size;
    }

    /**
     * 检查是否需要统计信息
     */
    public boolean needsStats() {
        return statsTypes != null && !statsTypes.isEmpty();
    }

    /**
     * 检查是否需要关联查询
     */
    public boolean needsJoinQuery() {
        return withHoldings != null || withPendingTransactions != null;
    }

    /**
     * 获取查询摘要
     */
    public String getQuerySummary() {
        StringBuilder summary = new StringBuilder();
        
        if (userId != null) {
            summary.append("用户ID:").append(userId).append("; ");
        }
        if (accountType != null) {
            summary.append("账户类型:").append(accountType).append("; ");
        }
        if (accountStatus != null) {
            summary.append("账户状态:").append(accountStatus).append("; ");
        }
        if (riskLevel != null) {
            summary.append("风险等级:").append(riskLevel).append("; ");
        }
        if (minBalance != null || maxBalance != null) {
            summary.append("余额范围:").append(minBalance).append("-").append(maxBalance).append("; ");
        }
        
        String result = summary.toString();
        return result.endsWith("; ") ? result.substring(0, result.length() - 2) : result;
    }
}