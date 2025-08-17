package com.citi.wmp.risk.model;

import com.citi.wmp.common.model.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 风险评估实体
 */
@Entity
@Table(name = "risk_assessments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskAssessment extends BaseEntity {

    @Column(name = "order_no", nullable = false)
    private String orderNo;

    @Column(name = "account_id", nullable = false)
    private String accountId;

    @Column(name = "product_id", nullable = false)
    private String productId;

    @Column(name = "risk_score", nullable = false)
    private Integer riskScore;

    @Column(name = "risk_level", length = 20)
    private String riskLevel;

    @Column(name = "assessment_type", length = 20)
    @Enumerated(EnumType.STRING)
    private AssessmentType assessmentType;

    @Column(name = "assessment_status", length = 20)
    @Enumerated(EnumType.STRING)
    private AssessmentStatus assessmentStatus;

    @Column(name = "order_amount", precision = 20, scale = 4)
    private BigDecimal orderAmount;

    @Column(name = "daily_limit", precision = 20, scale = 4)
    private BigDecimal dailyLimit;

    @Column(name = "single_limit", precision = 20, scale = 4)
    private BigDecimal singleLimit;

    @Column(name = "compliance_result")
    private Boolean complianceResult;

    @Column(name = "compliance_details", length = 500)
    private String complianceDetails;

    @Column(name = "assessment_time")
    private LocalDateTime assessmentTime;

    @Column(name = "completion_time")
    private LocalDateTime completionTime;

    @Column(name = "remarks", length = 500)
    private String remarks;

    /**
     * 评估类型
     */
    public enum AssessmentType {
        ORDER_RISK,          // 订单风险评估
        POSITION_RISK,       // 持仓风险评估
        ACCOUNT_RISK,        // 账户风险评估
        PRODUCT_RISK,        // 产品风险评估
        COMPLIANCE_CHECK     // 合规检查
    }

    /**
     * 评估状态
     */
    public enum AssessmentStatus {
        PENDING,             // 待评估
        PROCESSING,          // 评估中
        COMPLETED,           // 已完成
        REJECTED,            // 已拒绝
        FAILED               // 失败
    }

    @PrePersist
    public void prePersist() {
        if (assessmentStatus == null) {
            assessmentStatus = AssessmentStatus.PENDING;
        }
        if (assessmentTime == null) {
            assessmentTime = LocalDateTime.now();
        }
    }

    /**
     * 设置风险等级
     */
    public void setRiskLevelByScore() {
        if (riskScore >= 80) {
            this.riskLevel = "HIGH";
        } else if (riskScore >= 50) {
            this.riskLevel = "MEDIUM";
        } else {
            this.riskLevel = "LOW";
        }
    }
}