package com.citi.wmp.risk.entity;

import com.citi.wmp.common.entity.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 风险评估实体类
 *
 * @author Wealth Management Platform Team
 */
@Entity
@Table(name = "risk_assessments", indexes = {
        @Index(name = "idx_account_id", columnList = "account_id"),
        @Index(name = "idx_user_id", columnList = "user_id"),
        @Index(name = "idx_assessment_date", columnList = "assessment_date"),
        @Index(name = "idx_risk_level", columnList = "risk_level"),
        @Index(name = "idx_status", columnList = "status")
})
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Comment("风险评估表")
public class RiskAssessment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("评估ID")
    private Long id;

    @Column(name = "account_id", nullable = false)
    @NotNull(message = "账户ID不能为空")
    @Comment("关联账户ID")
    private Long accountId;

    @Column(name = "user_id", nullable = false)
    @NotNull(message = "用户ID不能为空")
    @Comment("关联用户ID")
    private Long userId;

    @Column(name = "assessment_type", nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    @NotNull(message = "评估类型不能为空")
    @Comment("评估类型")
    private AssessmentType assessmentType;

    @Column(name = "risk_level", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    @NotNull(message = "风险等级不能为空")
    @Comment("风险等级")
    private RiskLevel riskLevel;

    @Column(name = "risk_score", nullable = false, precision = 5, scale = 2)
    @NotNull(message = "风险评分不能为空")
    @DecimalMin(value = "0.00", message = "风险评分不能小于0")
    @DecimalMax(value = "100.00", message = "风险评分不能大于100")
    @Comment("风险评分(0-100)")
    private BigDecimal riskScore;

    @Column(name = "assessment_date", nullable = false)
    @NotNull(message = "评估日期不能为空")
    @Comment("评估日期")
    private LocalDateTime assessmentDate;

    @Column(name = "valid_until")
    @Comment("有效期至")
    private LocalDateTime validUntil;

    @Column(name = "assessment_method", length = 50)
    @Comment("评估方法")
    private String assessmentMethod;

    @Column(name = "model_version", length = 20)
    @Comment("模型版本")
    private String modelVersion;

    @ElementCollection
    @CollectionTable(name = "risk_assessment_factors", 
                    joinColumns = @JoinColumn(name = "assessment_id"))
    @MapKeyColumn(name = "factor_name")
    @Column(name = "factor_value")
    @Comment("风险因子评分")
    private Map<String, BigDecimal> riskFactors;

    @ElementCollection
    @CollectionTable(name = "risk_assessment_metrics", 
                    joinColumns = @JoinColumn(name = "assessment_id"))
    @MapKeyColumn(name = "metric_name")
    @Column(name = "metric_value")
    @Comment("风险指标")
    private Map<String, BigDecimal> riskMetrics;

    @Column(name = "confidence_level", precision = 5, scale = 4)
    @DecimalMin(value = "0.0000", message = "置信度不能小于0")
    @DecimalMax(value = "1.0000", message = "置信度不能大于1")
    @Comment("置信度")
    private BigDecimal confidenceLevel;

    @Column(name = "var_1d", precision = 15, scale = 2)
    @Comment("1日风险价值(VaR)")
    private BigDecimal var1d;

    @Column(name = "var_10d", precision = 15, scale = 2)
    @Comment("10日风险价值(VaR)")
    private BigDecimal var10d;

    @Column(name = "expected_shortfall", precision = 15, scale = 2)
    @Comment("预期损失(ES)")
    private BigDecimal expectedShortfall;

    @Column(name = "maximum_drawdown", precision = 5, scale = 4)
    @Comment("最大回撤")
    private BigDecimal maximumDrawdown;

    @Column(name = "sharpe_ratio", precision = 8, scale = 4)
    @Comment("夏普比率")
    private BigDecimal sharpeRatio;

    @Column(name = "beta", precision = 8, scale = 4)
    @Comment("贝塔系数")
    private BigDecimal beta;

    @Column(name = "volatility", precision = 8, scale = 4)
    @Comment("波动率")
    private BigDecimal volatility;

    @Column(name = "status", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    @NotNull(message = "状态不能为空")
    @Comment("评估状态")
    private AssessmentStatus status;

    @Column(name = "assessor_id")
    @Comment("评估人员ID")
    private Long assessorId;

    @Column(name = "assessor_name", length = 100)
    @Comment("评估人员姓名")
    private String assessorName;

    @Column(name = "review_required")
    @Comment("是否需要复核")
    private Boolean reviewRequired;

    @Column(name = "reviewer_id")
    @Comment("复核人员ID")
    private Long reviewerId;

    @Column(name = "reviewer_name", length = 100)
    @Comment("复核人员姓名")
    private String reviewerName;

    @Column(name = "review_date")
    @Comment("复核日期")
    private LocalDateTime reviewDate;

    @Column(name = "review_comments", columnDefinition = "TEXT")
    @Comment("复核意见")
    private String reviewComments;

    @Column(name = "recommendations", columnDefinition = "TEXT")
    @Comment("风险建议")
    private String recommendations;

    @Column(name = "next_assessment_date")
    @Comment("下次评估日期")
    private LocalDateTime nextAssessmentDate;

    @Column(name = "data_source", length = 100)
    @Comment("数据来源")
    private String dataSource;

    @Column(name = "calculation_details", columnDefinition = "TEXT")
    @Comment("计算详情")
    private String calculationDetails;

    @Column(name = "remarks", columnDefinition = "TEXT")
    @Comment("备注")
    private String remarks;

    /**
     * 评估类型枚举
     */
    public enum AssessmentType {
        INITIAL("初始评估"),
        PERIODIC("定期评估"),
        TRIGGERED("触发评估"),
        MANUAL("手动评估"),
        AUTOMATED("自动评估");

        private final String description;

        AssessmentType(String description) {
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
        VERY_LOW("极低风险", 1),
        LOW("低风险", 2),
        MEDIUM("中等风险", 3),
        HIGH("高风险", 4),
        VERY_HIGH("极高风险", 5);

        private final String description;
        private final int level;

        RiskLevel(String description, int level) {
            this.description = description;
            this.level = level;
        }

        public String getDescription() {
            return description;
        }

        public int getLevel() {
            return level;
        }

        public static RiskLevel fromScore(BigDecimal score) {
            if (score.compareTo(BigDecimal.valueOf(20)) <= 0) {
                return VERY_LOW;
            } else if (score.compareTo(BigDecimal.valueOf(40)) <= 0) {
                return LOW;
            } else if (score.compareTo(BigDecimal.valueOf(60)) <= 0) {
                return MEDIUM;
            } else if (score.compareTo(BigDecimal.valueOf(80)) <= 0) {
                return HIGH;
            } else {
                return VERY_HIGH;
            }
        }
    }

    /**
     * 评估状态枚举
     */
    public enum AssessmentStatus {
        PENDING("待评估"),
        IN_PROGRESS("评估中"),
        COMPLETED("已完成"),
        UNDER_REVIEW("复核中"),
        APPROVED("已批准"),
        REJECTED("已拒绝"),
        EXPIRED("已过期"),
        CANCELLED("已取消");

        private final String description;

        AssessmentStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    // 业务方法

    /**
     * 检查评估是否有效
     */
    public boolean isValid() {
        return status == AssessmentStatus.APPROVED && 
               (validUntil == null || validUntil.isAfter(LocalDateTime.now()));
    }

    /**
     * 检查是否已过期
     */
    public boolean isExpired() {
        return validUntil != null && validUntil.isBefore(LocalDateTime.now());
    }

    /**
     * 检查是否需要复核
     */
    public boolean needsReview() {
        return Boolean.TRUE.equals(reviewRequired) && 
               (status == AssessmentStatus.COMPLETED || status == AssessmentStatus.UNDER_REVIEW);
    }

    /**
     * 检查是否为高风险
     */
    public boolean isHighRisk() {
        return riskLevel == RiskLevel.HIGH || riskLevel == RiskLevel.VERY_HIGH;
    }

    /**
     * 获取风险等级数值
     */
    public int getRiskLevelValue() {
        return riskLevel != null ? riskLevel.getLevel() : 0;
    }

    /**
     * 检查是否需要重新评估
     */
    public boolean needsReassessment() {
        return nextAssessmentDate != null && nextAssessmentDate.isBefore(LocalDateTime.now());
    }

    /**
     * 获取风险因子评分
     */
    public BigDecimal getRiskFactorScore(String factorName) {
        return riskFactors != null ? riskFactors.get(factorName) : BigDecimal.ZERO;
    }

    /**
     * 获取风险指标值
     */
    public BigDecimal getRiskMetricValue(String metricName) {
        return riskMetrics != null ? riskMetrics.get(metricName) : BigDecimal.ZERO;
    }

    /**
     * 检查置信度是否足够
     */
    public boolean hasHighConfidence() {
        return confidenceLevel != null && confidenceLevel.compareTo(BigDecimal.valueOf(0.95)) >= 0;
    }

    /**
     * 获取评估年龄（天数）
     */
    public long getAssessmentAgeDays() {
        return java.time.temporal.ChronoUnit.DAYS.between(assessmentDate, LocalDateTime.now());
    }

    /**
     * 检查是否为自动评估
     */
    public boolean isAutomatedAssessment() {
        return assessmentType == AssessmentType.AUTOMATED;
    }

    /**
     * 检查评估是否最终完成
     */
    public boolean isFinalStatus() {
        return status == AssessmentStatus.APPROVED || 
               status == AssessmentStatus.REJECTED || 
               status == AssessmentStatus.EXPIRED || 
               status == AssessmentStatus.CANCELLED;
    }

    /**
     * 获取风险评估摘要
     */
    public String getAssessmentSummary() {
        return String.format("风险等级: %s, 评分: %s, 状态: %s, 评估日期: %s",
                riskLevel.getDescription(),
                riskScore,
                status.getDescription(),
                assessmentDate.toLocalDate());
    }
}