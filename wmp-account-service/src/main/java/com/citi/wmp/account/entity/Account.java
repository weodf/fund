package com.citi.wmp.account.entity;

import com.citi.wmp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 账户实体类
 * <p>
 * 表示用户的投资账户信息
 *
 * @author Wealth Management Platform Team
 */
@Entity
@Table(name = "accounts", indexes = {
        @Index(name = "idx_account_number", columnList = "accountNumber", unique = true),
        @Index(name = "idx_user_id", columnList = "userId"),
        @Index(name = "idx_account_type", columnList = "accountType"),
        @Index(name = "idx_status", columnList = "status"),
        @Index(name = "idx_created_at", columnList = "createdAt")
})
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class Account extends BaseEntity {

    /**
     * 账户编号（唯一标识）
     */
    @Column(name = "account_number", nullable = false, unique = true, length = 32)
    @NotBlank(message = "账户编号不能为空")
    @Size(max = 32, message = "账户编号长度不能超过32个字符")
    private String accountNumber;

    /**
     * 用户ID
     */
    @Column(name = "user_id", nullable = false)
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /**
     * 账户名称
     */
    @Column(name = "account_name", nullable = false, length = 100)
    @NotBlank(message = "账户名称不能为空")
    @Size(max = 100, message = "账户名称长度不能超过100个字符")
    private String accountName;

    /**
     * 账户类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false, length = 20)
    @NotNull(message = "账户类型不能为空")
    private AccountType accountType;

    /**
     * 账户状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @NotNull(message = "账户状态不能为空")
    private AccountStatus status;

    /**
     * 账户余额
     */
    @Column(name = "balance", nullable = false, precision = 19, scale = 4)
    @NotNull(message = "账户余额不能为空")
    @DecimalMin(value = "0.0", message = "账户余额不能为负数")
    private BigDecimal balance;

    /**
     * 可用余额
     */
    @Column(name = "available_balance", nullable = false, precision = 19, scale = 4)
    @NotNull(message = "可用余额不能为空")
    @DecimalMin(value = "0.0", message = "可用余额不能为负数")
    private BigDecimal availableBalance;

    /**
     * 冻结金额
     */
    @Column(name = "frozen_amount", nullable = false, precision = 19, scale = 4)
    @NotNull(message = "冻结金额不能为空")
    @DecimalMin(value = "0.0", message = "冻结金额不能为负数")
    private BigDecimal frozenAmount;

    /**
     * 币种
     */
    @Column(name = "currency", nullable = false, length = 3)
    @NotBlank(message = "币种不能为空")
    @Size(min = 3, max = 3, message = "币种必须为3位字符")
    private String currency;

    /**
     * 风险等级
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", nullable = false, length = 20)
    @NotNull(message = "风险等级不能为空")
    private RiskLevel riskLevel;

    /**
     * 开户时间
     */
    @Column(name = "opened_at", nullable = false)
    @NotNull(message = "开户时间不能为空")
    private LocalDateTime openedAt;

    /**
     * 关闭时间
     */
    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    /**
     * 最后交易时间
     */
    @Column(name = "last_transaction_at")
    private LocalDateTime lastTransactionAt;

    /**
     * 账户描述
     */
    @Column(name = "description", length = 500)
    @Size(max = 500, message = "账户描述长度不能超过500个字符")
    private String description;

    /**
     * 是否为默认账户
     */
    @Column(name = "is_default", nullable = false)
    @NotNull(message = "是否为默认账户不能为空")
    private Boolean isDefault;

    /**
     * 账户持仓列表
     */
    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @ToString.Exclude
    private List<AccountHolding> holdings;

    /**
     * 账户交易记录列表
     */
    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @ToString.Exclude
    private List<AccountTransaction> transactions;

    /**
     * 账户类型枚举
     */
    public enum AccountType {
        SAVINGS("储蓄账户"),
        INVESTMENT("投资账户"),
        TRADING("交易账户"),
        PENSION("养老账户"),
        INSURANCE("保险账户");

        private final String description;

        AccountType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 账户状态枚举
     */
    public enum AccountStatus {
        ACTIVE("活跃"),
        INACTIVE("非活跃"),
        SUSPENDED("暂停"),
        CLOSED("关闭"),
        FROZEN("冻结");

        private final String description;

        AccountStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 风险等级枚举
     */
    public enum RiskLevel {
        CONSERVATIVE("保守型"),
        MODERATE("稳健型"),
        BALANCED("平衡型"),
        AGGRESSIVE("积极型"),
        SPECULATIVE("激进型");

        private final String description;

        RiskLevel(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 检查账户是否可用
     */
    public boolean isAvailable() {
        return AccountStatus.ACTIVE.equals(this.status);
    }

    /**
     * 检查账户是否被冻结
     */
    public boolean isFrozen() {
        return AccountStatus.FROZEN.equals(this.status);
    }

    /**
     * 检查账户是否已关闭
     */
    public boolean isClosed() {
        return AccountStatus.CLOSED.equals(this.status);
    }

    /**
     * 获取账户总资产
     */
    public BigDecimal getTotalAssets() {
        return balance;
    }

    /**
     * 检查余额是否充足
     */
    public boolean hasSufficientBalance(BigDecimal amount) {
        return availableBalance.compareTo(amount) >= 0;
    }
}