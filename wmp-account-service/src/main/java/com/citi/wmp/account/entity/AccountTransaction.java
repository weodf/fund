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
 * 账户交易记录实体类
 * <p>
 * 记录账户的所有交易活动
 *
 * @author Wealth Management Platform Team
 */
@Entity
@Table(name = "account_transactions", indexes = {
        @Index(name = "idx_account_id", columnList = "accountId"),
        @Index(name = "idx_transaction_no", columnList = "transactionNo", unique = true),
        @Index(name = "idx_transaction_type", columnList = "transactionType"),
        @Index(name = "idx_transaction_status", columnList = "status"),
        @Index(name = "idx_transaction_date", columnList = "transactionDate"),
        @Index(name = "idx_product_id", columnList = "productId"),
        @Index(name = "idx_order_id", columnList = "orderId")
})
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AccountTransaction extends BaseEntity {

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
     * 交易流水号
     */
    @Column(name = "transaction_no", nullable = false, unique = true, length = 64)
    @NotBlank(message = "交易流水号不能为空")
    @Size(max = 64, message = "交易流水号长度不能超过64个字符")
    private String transactionNo;

    /**
     * 交易类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false, length = 30)
    @NotNull(message = "交易类型不能为空")
    private TransactionType transactionType;

    /**
     * 交易状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @NotNull(message = "交易状态不能为空")
    private TransactionStatus status;

    /**
     * 产品ID（如果是产品相关交易）
     */
    @Column(name = "product_id")
    private Long productId;

    /**
     * 产品代码
     */
    @Column(name = "product_code", length = 32)
    @Size(max = 32, message = "产品代码长度不能超过32个字符")
    private String productCode;

    /**
     * 产品名称
     */
    @Column(name = "product_name", length = 200)
    @Size(max = 200, message = "产品名称长度不能超过200个字符")
    private String productName;

    /**
     * 订单ID（如果是订单相关交易）
     */
    @Column(name = "order_id")
    private Long orderId;

    /**
     * 交易数量
     */
    @Column(name = "quantity", precision = 19, scale = 4)
    @DecimalMin(value = "0.0", message = "交易数量不能为负数")
    private BigDecimal quantity;

    /**
     * 交易价格
     */
    @Column(name = "price", precision = 19, scale = 4)
    @DecimalMin(value = "0.0", message = "交易价格不能为负数")
    private BigDecimal price;

    /**
     * 交易金额
     */
    @Column(name = "amount", nullable = false, precision = 19, scale = 4)
    @NotNull(message = "交易金额不能为空")
    private BigDecimal amount;

    /**
     * 手续费
     */
    @Column(name = "fee", nullable = false, precision = 19, scale = 4)
    @NotNull(message = "手续费不能为空")
    @DecimalMin(value = "0.0", message = "手续费不能为负数")
    private BigDecimal fee;

    /**
     * 实际金额（交易金额 ± 手续费）
     */
    @Column(name = "net_amount", nullable = false, precision = 19, scale = 4)
    @NotNull(message = "实际金额不能为空")
    private BigDecimal netAmount;

    /**
     * 交易前余额
     */
    @Column(name = "balance_before", nullable = false, precision = 19, scale = 4)
    @NotNull(message = "交易前余额不能为空")
    @DecimalMin(value = "0.0", message = "交易前余额不能为负数")
    private BigDecimal balanceBefore;

    /**
     * 交易后余额
     */
    @Column(name = "balance_after", nullable = false, precision = 19, scale = 4)
    @NotNull(message = "交易后余额不能为空")
    @DecimalMin(value = "0.0", message = "交易后余额不能为负数")
    private BigDecimal balanceAfter;

    /**
     * 币种
     */
    @Column(name = "currency", nullable = false, length = 3)
    @NotBlank(message = "币种不能为空")
    @Size(min = 3, max = 3, message = "币种必须为3位字符")
    private String currency;

    /**
     * 交易日期
     */
    @Column(name = "transaction_date", nullable = false)
    @NotNull(message = "交易日期不能为空")
    private LocalDateTime transactionDate;

    /**
     * 结算日期
     */
    @Column(name = "settlement_date")
    private LocalDateTime settlementDate;

    /**
     * 交易渠道
     */
    @Column(name = "channel", length = 50)
    @Size(max = 50, message = "交易渠道长度不能超过50个字符")
    private String channel;

    /**
     * 交易描述
     */
    @Column(name = "description", length = 500)
    @Size(max = 500, message = "交易描述长度不能超过500个字符")
    private String description;

    /**
     * 备注
     */
    @Column(name = "remarks", length = 500)
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remarks;

    /**
     * 关联交易ID（用于冲正、撤销等）
     */
    @Column(name = "related_transaction_id")
    private Long relatedTransactionId;

    /**
     * 交易类型枚举
     */
    public enum TransactionType {
        DEPOSIT("存款"),
        WITHDRAWAL("取款"),
        PURCHASE("申购"),
        REDEMPTION("赎回"),
        DIVIDEND("分红"),
        INTEREST("利息"),
        FEE("费用"),
        TRANSFER_IN("转入"),
        TRANSFER_OUT("转出"),
        ADJUSTMENT("调整"),
        REVERSAL("冲正"),
        REFUND("退款");

        private final String description;

        TransactionType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }

        /**
         * 检查是否为资金流入交易
         */
        public boolean isInflow() {
            return this == DEPOSIT || this == DIVIDEND || this == INTEREST || 
                   this == TRANSFER_IN || this == REFUND;
        }

        /**
         * 检查是否为资金流出交易
         */
        public boolean isOutflow() {
            return this == WITHDRAWAL || this == PURCHASE || this == FEE || 
                   this == TRANSFER_OUT;
        }
    }

    /**
     * 交易状态枚举
     */
    public enum TransactionStatus {
        PENDING("待处理"),
        PROCESSING("处理中"),
        SUCCESS("成功"),
        FAILED("失败"),
        CANCELLED("已取消"),
        REVERSED("已冲正");

        private final String description;

        TransactionStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }

        /**
         * 检查是否为最终状态
         */
        public boolean isFinalStatus() {
            return this == SUCCESS || this == FAILED || this == CANCELLED || this == REVERSED;
        }

        /**
         * 检查是否为成功状态
         */
        public boolean isSuccessful() {
            return this == SUCCESS;
        }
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
}