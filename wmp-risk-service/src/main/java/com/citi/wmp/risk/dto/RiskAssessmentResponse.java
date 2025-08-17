package com.citi.wmp.risk.dto;

import com.citi.wmp.risk.model.RiskAssessment.AssessmentStatus;
import com.citi.wmp.risk.model.RiskAssessment.AssessmentType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 风险评估响应DTO
 */
@Data
@Builder
public class RiskAssessmentResponse {

    /**
     * 评估ID
     */
    private Long id;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 账户ID
     */
    private String accountId;

    /**
     * 产品ID
     */
    private String productId;

    /**
     * 风险分数
     */
    private Integer riskScore;

    /**
     * 风险等级
     */
    private String riskLevel;

    /**
     * 评估类型
     */
    private AssessmentType assessmentType;

    /**
     * 评估状态
     */
    private AssessmentStatus assessmentStatus;

    /**
     * 订单金额
     */
    private BigDecimal orderAmount;

    /**
     * 日交易限额
     */
    private BigDecimal dailyLimit;

    /**
     * 单笔限额
     */
    private BigDecimal singleLimit;

    /**
     * 合规结果
     */
    private Boolean complianceResult;

    /**
     * 合规详情
     */
    private String complianceDetails;

    /**
     * 评估时间
     */
    private LocalDateTime assessmentTime;

    /**
     * 完成时间
     */
    private LocalDateTime completionTime;

    /**
     * 备注
     */
    private String remarks;

    /**
     * 是否成功
     */
    private boolean success;

    /**
     * 错误码
     */
    private String errorCode;

    /**
     * 错误信息
     */
    private String errorMessage;
}