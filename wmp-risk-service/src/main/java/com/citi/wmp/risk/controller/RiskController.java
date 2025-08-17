package com.citi.wmp.risk.controller;

import com.citi.wmp.common.model.ApiResponse;
import com.citi.wmp.risk.dto.RiskAssessmentRequest;
import com.citi.wmp.risk.dto.RiskAssessmentResponse;
import com.citi.wmp.risk.model.RiskAssessment;
import com.citi.wmp.risk.service.RiskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 风险评估控制器
 */
@Tag(name = "风险评估接口", description = "提供风险评估相关的API")
@RestController
@RequestMapping("/api/v1/risk")
@RequiredArgsConstructor
public class RiskController {

    private final RiskService riskService;

    @Operation(summary = "创建风险评估")
    @PostMapping("/assessments")
    public ApiResponse<RiskAssessmentResponse> createAssessment(
            @Valid @RequestBody RiskAssessmentRequest request) {
        var assessment = riskService.createRiskAssessment(
                request.getOrderNo(),
                request.getAccountId(),
                request.getProductId(),
                request.getAssessmentType(),
                request.getOrderAmount());

        return ApiResponse.success(convertToResponse(assessment));
    }

    @Operation(summary = "执行风险评估")
    @PostMapping("/assessments/{id}/assess")
    public ApiResponse<RiskAssessmentResponse> performAssessment(@PathVariable Long id) {
        var assessment = riskService.performRiskAssessment(id);
        return ApiResponse.success(convertToResponse(assessment));
    }

    @Operation(summary = "执行合规检查")
    @PostMapping("/assessments/{id}/compliance")
    public ApiResponse<RiskAssessmentResponse> performComplianceCheck(@PathVariable Long id) {
        var assessment = riskService.performComplianceCheck(id);
        return ApiResponse.success(convertToResponse(assessment));
    }

    @Operation(summary = "获取订单风险评估")
    @GetMapping("/assessments/order/{orderNo}")
    public ApiResponse<RiskAssessmentResponse> getAssessmentByOrderNo(@PathVariable String orderNo) {
        var assessment = riskService.getLatestAssessmentByOrderNo(orderNo);
        return ApiResponse.success(convertToResponse(assessment));
    }

    @Operation(summary = "获取账户风险评估列表")
    @GetMapping("/assessments/account/{accountId}")
    public ApiResponse<List<RiskAssessmentResponse>> getAccountAssessments(@PathVariable String accountId) {
        var assessments = riskService.getAccountAssessments(accountId);
        return ApiResponse.success(assessments.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList()));
    }

    @Operation(summary = "获取产品风险评估列表")
    @GetMapping("/assessments/product/{productId}")
    public ApiResponse<List<RiskAssessmentResponse>> getProductAssessments(@PathVariable String productId) {
        var assessments = riskService.getProductAssessments(productId);
        return ApiResponse.success(assessments.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList()));
    }

    @Operation(summary = "获取高风险评估列表")
    @GetMapping("/assessments/high-risk")
    public ApiResponse<List<RiskAssessmentResponse>> getHighRiskAssessments(
            @RequestParam(defaultValue = "80") Integer minScore) {
        var assessments = riskService.getHighRiskAssessments(minScore);
        return ApiResponse.success(assessments.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList()));
    }

    @Operation(summary = "清理过期评估")
    @PostMapping("/assessments/cleanup")
    public ApiResponse<Integer> cleanupStaleAssessments(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime cutoffTime) {
        int count = riskService.cleanupStaleAssessments(cutoffTime);
        return ApiResponse.success(count);
    }

    @Operation(summary = "获取账户风险等级分布")
    @GetMapping("/statistics/account/{accountId}/risk-levels")
    public ApiResponse<Map<String, Long>> getAccountRiskLevelDistribution(@PathVariable String accountId) {
        var distribution = riskService.getRiskLevelDistributionByAccount(accountId);
        return ApiResponse.success(distribution);
    }

    @Operation(summary = "获取产品风险等级分布")
    @GetMapping("/statistics/product/{productId}/risk-levels")
    public ApiResponse<Map<String, Long>> getProductRiskLevelDistribution(@PathVariable String productId) {
        var distribution = riskService.getRiskLevelDistributionByProduct(productId);
        return ApiResponse.success(distribution);
    }

    @Operation(summary = "检查账户交易限额")
    @GetMapping("/limits/account/{accountId}/check")
    public ApiResponse<Boolean> checkAccountTradingLimit(
            @PathVariable String accountId,
            @RequestParam BigDecimal amount) {
        boolean withinLimit = riskService.checkAccountTradingLimit(accountId, amount);
        return ApiResponse.success(withinLimit);
    }

    @Operation(summary = "获取账户当日交易金额")
    @GetMapping("/statistics/account/{accountId}/daily-amount")
    public ApiResponse<BigDecimal> getAccountDailyOrderAmount(@PathVariable String accountId) {
        var amount = riskService.getAccountDailyOrderAmount(accountId);
        return ApiResponse.success(amount);
    }

    /**
     * 转换为响应DTO
     */
    private RiskAssessmentResponse convertToResponse(RiskAssessment assessment) {
        return RiskAssessmentResponse.builder()
                .id(assessment.getId())
                .orderNo(assessment.getOrderNo())
                .accountId(assessment.getAccountId())
                .productId(assessment.getProductId())
                .riskScore(assessment.getRiskScore())
                .riskLevel(assessment.getRiskLevel())
                .assessmentType(assessment.getAssessmentType())
                .assessmentStatus(assessment.getAssessmentStatus())
                .orderAmount(assessment.getOrderAmount())
                .dailyLimit(assessment.getDailyLimit())
                .singleLimit(assessment.getSingleLimit())
                .complianceResult(assessment.getComplianceResult())
                .complianceDetails(assessment.getComplianceDetails())
                .assessmentTime(assessment.getAssessmentTime())
                .completionTime(assessment.getCompletionTime())
                .remarks(assessment.getRemarks())
                .success(true)
                .build();
    }
}