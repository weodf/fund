package com.citi.wmp.product.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * 理财产品实体类
 * <p>
 * 定义理财产品的核心属性和关系，包括：
 * 1. 基本信息：产品代码、名称、类型、风险等级等
 * 2. 收益信息：预期收益率、实际收益率、净值等
 * 3. 期限信息：发行日期、认购期、成立日期、到期日期等
 * 4. 规模信息：发行规模、认购规模等
 * 5. 状态信息：产品状态、是否可赎回等
 * 
 * @author Wealth Management Platform Team
 */
@Entity
@Table(name = "t_product")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
public class Product {

    /**
     * 产品ID，主键
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 产品代码，唯一标识
     */
    @Column(name = "product_code", unique = true, nullable = false, length = 32)
    private String productCode;

    /**
     * 产品名称
     */
    @Column(name = "product_name", nullable = false, length = 128)
    private String productName;

    /**
     * 产品简称
     */
    @Column(name = "short_name", length = 64)
    private String shortName;

    /**
     * 产品类型
     * <p>
     * 例如：固定收益类、浮动收益类、混合类等
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "product_type", nullable = false, length = 32)
    private ProductType productType;

    /**
     * 产品子类型
     * <p>
     * 例如：债券型、货币型、股票型、混合型等
     */
    @Column(name = "product_subtype", length = 32)
    private String productSubtype;

    /**
     * 风险等级
     * <p>
     * 1-低风险，2-中低风险，3-中风险，4-中高风险，5-高风险
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", nullable = false, length = 16)
    private RiskLevel riskLevel;

    /**
     * 产品状态
     * <p>
     * 规划中、发行中、认购中、成立、运行中、到期、清算中、已结束等
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private ProductStatus status;

    /**
     * 币种
     * <p>
     * 例如：CNY、USD、EUR等
     */
    @Column(name = "currency", nullable = false, length = 16)
    private String currency;

    /**
     * 产品期限（天）
     * <p>
     * 产品从成立到到期的天数
     */
    @Column(name = "duration_days")
    private Integer durationDays;

    /**
     * 最低认购金额
     */
    @Column(name = "min_investment_amount", precision = 19, scale = 4)
    private BigDecimal minInvestmentAmount;

    /**
     * 递增金额
     * <p>
     * 超过最低认购金额后，每次递增的最小金额
     */
    @Column(name = "increment_amount", precision = 19, scale = 4)
    private BigDecimal incrementAmount;

    /**
     * 发行规模
     * <p>
     * 产品计划发行的总规模
     */
    @Column(name = "issue_size", precision = 19, scale = 4)
    private BigDecimal issueSize;

    /**
     * 当前规模
     * <p>
     * 产品当前的实际规模
     */
    @Column(name = "current_size", precision = 19, scale = 4)
    private BigDecimal currentSize;

    /**
     * 预期年化收益率（最低）
     * <p>
     * 百分比，例如：3.5表示3.5%
     */
    @Column(name = "expected_return_rate_min", precision = 10, scale = 4)
    private BigDecimal expectedReturnRateMin;

    /**
     * 预期年化收益率（最高）
     * <p>
     * 百分比，例如：5.0表示5.0%
     */
    @Column(name = "expected_return_rate_max", precision = 10, scale = 4)
    private BigDecimal expectedReturnRateMax;

    /**
     * 当前净值
     * <p>
     * 产品的最新净值
     */
    @Column(name = "current_nav", precision = 19, scale = 6)
    private BigDecimal currentNav;

    /**
     * 累计净值
     * <p>
     * 产品的累计净值
     */
    @Column(name = "accumulated_nav", precision = 19, scale = 6)
    private BigDecimal accumulatedNav;

    /**
     * 净值日期
     * <p>
     * 最新净值的日期
     */
    @Column(name = "nav_date")
    private LocalDate navDate;

    /**
     * 发行日期
     * <p>
     * 产品开始发行的日期
     */
    @Column(name = "issue_date")
    private LocalDate issueDate;

    /**
     * 认购开始日期
     * <p>
     * 产品开始认购的日期
     */
    @Column(name = "subscription_start_date")
    private LocalDate subscriptionStartDate;

    /**
     * 认购结束日期
     * <p>
     * 产品结束认购的日期
     */
    @Column(name = "subscription_end_date")
    private LocalDate subscriptionEndDate;

    /**
     * 成立日期
     * <p>
     * 产品成立的日期
     */
    @Column(name = "establishment_date")
    private LocalDate establishmentDate;

    /**
     * 到期日期
     * <p>
     * 产品到期的日期
     */
    @Column(name = "maturity_date")
    private LocalDate maturityDate;

    /**
     * 是否可赎回
     * <p>
     * true表示可以赎回，false表示不可赎回
     */
    @Column(name = "is_redeemable")
    private Boolean isRedeemable;

    /**
     * 赎回方式
     * <p>
     * 例如：T+0、T+1、T+3等
     */
    @Column(name = "redemption_type", length = 32)
    private String redemptionType;

    /**
     * 赎回费率
     * <p>
     * 百分比，例如：0.5表示0.5%
     */
    @Column(name = "redemption_fee_rate", precision = 10, scale = 4)
    private BigDecimal redemptionFeeRate;

    /**
     * 管理人
     * <p>
     * 产品的管理机构
     */
    @Column(name = "manager", length = 128)
    private String manager;

    /**
     * 托管人
     * <p>
     * 产品的托管机构
     */
    @Column(name = "custodian", length = 128)
    private String custodian;

    /**
     * 产品描述
     * <p>
     * 产品的详细描述
     */
    @Column(name = "description", length = 2000)
    private String description;

    /**
     * 产品标签
     * <p>
     * 产品的标签，用于分类和检索
     */
    @ElementCollection
    @CollectionTable(name = "t_product_tag", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "tag")
    private Set<String> tags = new HashSet<>();

    /**
     * 创建时间
     */
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    @Column(name = "created_by", length = 64)
    private String createdBy;

    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * 更新人
     */
    @Column(name = "updated_by", length = 64)
    private String updatedBy;

    /**
     * 是否删除
     * <p>
     * 逻辑删除标志，true表示已删除，false表示未删除
     */
    @Column(name = "is_deleted")
    private Boolean isDeleted;

    /**
     * 产品类型枚举
     */
    public enum ProductType {
        /**
         * 固定收益类
         */
        FIXED_INCOME,
        
        /**
         * 浮动收益类
         */
        FLOATING_INCOME,
        
        /**
         * 混合类
         */
        HYBRID,
        
        /**
         * 结构性产品
         */
        STRUCTURED,
        
        /**
         * 私募股权
         */
        PRIVATE_EQUITY,
        
        /**
         * 另类投资
         */
        ALTERNATIVE
    }

    /**
     * 风险等级枚举
     */
    public enum RiskLevel {
        /**
         * 低风险
         */
        R1("低风险"),
        
        /**
         * 中低风险
         */
        R2("中低风险"),
        
        /**
         * 中风险
         */
        R3("中风险"),
        
        /**
         * 中高风险
         */
        R4("中高风险"),
        
        /**
         * 高风险
         */
        R5("高风险");

        private final String description;

        RiskLevel(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 产品状态枚举
     */
    public enum ProductStatus {
        /**
         * 规划中
         */
        PLANNING,
        
        /**
         * 发行中
         */
        ISSUING,
        
        /**
         * 认购中
         */
        SUBSCRIBING,
        
        /**
         * 成立
         */
        ESTABLISHED,
        
        /**
         * 运行中
         */
        RUNNING,
        
        /**
         * 到期
         */
        MATURED,
        
        /**
         * 清算中
         */
        LIQUIDATING,
        
        /**
         * 已结束
         */
        ENDED,
        
        /**
         * 提前终止
         */
        TERMINATED
    }

    /**
     * 实体创建前的操作
     */
    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        this.isDeleted = false;
        
        // 如果净值为空，初始化为1.0
        if (this.currentNav == null) {
            this.currentNav = BigDecimal.ONE;
        }
        if (this.accumulatedNav == null) {
            this.accumulatedNav = BigDecimal.ONE;
        }
    }

    /**
     * 实体更新前的操作
     */
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}