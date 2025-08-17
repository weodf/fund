package com.citi.wmp.risk.dto;

import com.citi.wmp.risk.model.RiskAssessment.AssessmentType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 风险评估请求DTO
 */
@Data
public class RiskAssessmentRequest {

    /**
     * 订单号
     */
    @NotBlank(message = "订单号不能为空")
    private String orderNo;

    /**
     * 账户ID
     */
    @NotBlank(message = "账户ID不能为空")
    private String accountId;

    /**
     * 产品ID
     */
    @NotBlank(message = "产品ID不能为空")
    private String productId;

    /**
     * 评估类型
     */
    @NotNull(message = "评估类型不能为空")
    private AssessmentType assessmentType;

    /**
     * 订单金额
     */
    @NotNull(message = "订单金额不能为空")
    @DecimalMin(value = "0", message = "订单金额必须大于0")
    private BigDecimal orderAmount;

    /**
     * 备注
     */
    private String remarks;
}