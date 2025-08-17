package com.citi.wmp.risk.service;

import com.citi.wmp.risk.model.RiskAssessment;
import com.citi.wmp.risk.model.RiskAssessment.AssessmentType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 风险评估服务接口
 */
public interface RiskService {

    /**
     * 创建风险评估
     */
    RiskAssessment createRiskAssessment(String orderNo, String accountId, String productId,
                                       AssessmentType type, BigDecimal amount);

    /**
     * 执行风险评估
     */
    RiskAssessment performRiskAssessment(Long assessmentId);

    /**
     * 执行合规检查
     */
    RiskAssessment performComplianceCheck(Long assessmentId);

    /**
     * 根据订单号获取最新风险评估
     */
    RiskAssessment getLatestAssessmentByOrderNo(String orderNo);

    /**
     * 获取账户风险评估列表
     */
    List<RiskAssessment> getAccountAssessments(String accountId);

    /**
     * 获取产品风险评估列表
     */
    List<RiskAssessment> getProductAssessments(String productId);

    /**
     * 获取高风险评估列表
     */
    List<RiskAssessment> getHighRiskAssessments(Integer minScore);

    /**
     * 批量处理待处理的风险评估
     */
    int processPendingAssessments();

    /**
     * 清理过期的风险评估
     */
    int cleanupStaleAssessments(LocalDateTime cutoffTime);

    /**
     * 获取账户风险等级分布
     */
    Map<String, Long> getRiskLevelDistributionByAccount(String accountId);

    /**
     * 获取产品风险等级分布
     */
    Map<String, Long> getRiskLevelDistributionByProduct(String productId);

    /**
     * 检查账户交易限额
     */
    boolean checkAccountTradingLimit(String accountId, BigDecimal amount);

    /**
     * 检查产品交易限额
     */
    boolean checkProductTradingLimit(String productId, BigDecimal amount);

    /**
     * 计算账户风险分数
     */
    int calculateAccountRiskScore(String accountId);

    /**
     * 计算产品风险分数
     */
    int calculateProductRiskScore(String productId);

    /**
     * 更新风险评估状态
     */
    RiskAssessment updateAssessmentStatus(Long assessmentId, RiskAssessment.AssessmentStatus status,
                                         String remarks);

    /**
     * 获取待合规检查的评估列表
     */
    List<RiskAssessment> getPendingComplianceChecks();

    /**
     * 获取账户当日累计交易金额
     */
    BigDecimal getAccountDailyOrderAmount(String accountId);
}