package com.citi.wmp.risk.service.impl;

import com.citi.wmp.common.exception.BusinessException;
import com.citi.wmp.risk.model.RiskAssessment;
import com.citi.wmp.risk.model.RiskAssessment.AssessmentStatus;
import com.citi.wmp.risk.model.RiskAssessment.AssessmentType;
import com.citi.wmp.risk.repository.RiskAssessmentRepository;
import com.citi.wmp.risk.service.RiskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 风险评估服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RiskServiceImpl implements RiskService {

    private final RiskAssessmentRepository riskAssessmentRepository;

    @Override
    @Transactional
    public RiskAssessment createRiskAssessment(String orderNo, String accountId, String productId,
                                              AssessmentType type, BigDecimal amount) {
        var assessment = RiskAssessment.builder()
                .orderNo(orderNo)
                .accountId(accountId)
                .productId(productId)
                .assessmentType(type)
                .orderAmount(amount)
                .build();

        return riskAssessmentRepository.save(assessment);
    }

    @Override
    @Transactional
    public RiskAssessment performRiskAssessment(Long assessmentId) {
        var assessment = riskAssessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new BusinessException("Risk assessment not found"));

        if (assessment.getAssessmentStatus() != AssessmentStatus.PENDING) {
            throw new BusinessException("Risk assessment is not in pending status");
        }

        assessment.setAssessmentStatus(AssessmentStatus.PROCESSING);
        riskAssessmentRepository.save(assessment);

        try {
            // 根据评估类型执行不同的风险评估
            switch (assessment.getAssessmentType()) {
                case ORDER_RISK:
                    assessment.setRiskScore(calculateOrderRiskScore(assessment));
                    break;
                case POSITION_RISK:
                    assessment.setRiskScore(calculatePositionRiskScore(assessment));
                    break;
                case ACCOUNT_RISK:
                    assessment.setRiskScore(calculateAccountRiskScore(assessment.getAccountId()));
                    break;
                case PRODUCT_RISK:
                    assessment.setRiskScore(calculateProductRiskScore(assessment.getProductId()));
                    break;
                default:
                    throw new BusinessException("Unsupported assessment type");
            }

            assessment.setRiskLevelByScore();
            assessment.setAssessmentStatus(AssessmentStatus.COMPLETED);
            assessment.setCompletionTime(LocalDateTime.now());

            return riskAssessmentRepository.save(assessment);
        } catch (Exception e) {
            assessment.setAssessmentStatus(AssessmentStatus.FAILED);
            assessment.setRemarks(e.getMessage());
            riskAssessmentRepository.save(assessment);
            throw e;
        }
    }

    @Override
    @Transactional
    public RiskAssessment performComplianceCheck(Long assessmentId) {
        var assessment = riskAssessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new BusinessException("Risk assessment not found"));

        if (assessment.getAssessmentType() != AssessmentType.COMPLIANCE_CHECK) {
            throw new BusinessException("Assessment is not a compliance check");
        }

        try {
            // 检查交易限额
            boolean withinLimit = checkAccountTradingLimit(
                    assessment.getAccountId(),
                    assessment.getOrderAmount());

            assessment.setComplianceResult(withinLimit);
            if (!withinLimit) {
                assessment.setComplianceDetails("Exceeds trading limit");
                assessment.setAssessmentStatus(AssessmentStatus.REJECTED);
            } else {
                assessment.setAssessmentStatus(AssessmentStatus.COMPLETED);
            }

            assessment.setCompletionTime(LocalDateTime.now());
            return riskAssessmentRepository.save(assessment);
        } catch (Exception e) {
            assessment.setAssessmentStatus(AssessmentStatus.FAILED);
            assessment.setRemarks(e.getMessage());
            riskAssessmentRepository.save(assessment);
            throw e;
        }
    }

    @Override
    public RiskAssessment getLatestAssessmentByOrderNo(String orderNo) {
        return riskAssessmentRepository.findFirstByOrderNoOrderByAssessmentTimeDesc(orderNo)
                .orElseThrow(() -> new BusinessException("Risk assessment not found"));
    }

    @Override
    public List<RiskAssessment> getAccountAssessments(String accountId) {
        return riskAssessmentRepository.findByAccountIdOrderByAssessmentTimeDesc(accountId);
    }

    @Override
    public List<RiskAssessment> getProductAssessments(String productId) {
        return riskAssessmentRepository.findByProductIdOrderByAssessmentTimeDesc(productId);
    }

    @Override
    public List<RiskAssessment> getHighRiskAssessments(Integer minScore) {
        return riskAssessmentRepository.findHighRiskAssessments(minScore, AssessmentStatus.COMPLETED);
    }

    @Override
    @Transactional
    public int processPendingAssessments() {
        var pendingAssessments = riskAssessmentRepository
                .findByAssessmentStatusOrderByAssessmentTimeAsc(AssessmentStatus.PENDING);

        int processedCount = 0;
        for (var assessment : pendingAssessments) {
            try {
                if (assessment.getAssessmentType() == AssessmentType.COMPLIANCE_CHECK) {
                    performComplianceCheck(assessment.getId());
                } else {
                    performRiskAssessment(assessment.getId());
                }
                processedCount++;
            } catch (Exception e) {
                log.error("Failed to process assessment: {}", assessment.getId(), e);
            }
        }
        return processedCount;
    }

    @Override
    @Transactional
    public int cleanupStaleAssessments(LocalDateTime cutoffTime) {
        var staleAssessments = riskAssessmentRepository.findStaleAssessments(cutoffTime);

        for (var assessment : staleAssessments) {
            assessment.setAssessmentStatus(AssessmentStatus.FAILED);
            assessment.setRemarks("Assessment timeout");
            assessment.setCompletionTime(LocalDateTime.now());
            riskAssessmentRepository.save(assessment);
        }

        return staleAssessments.size();
    }

    @Override
    public Map<String, Long> getRiskLevelDistributionByAccount(String accountId) {
        return riskAssessmentRepository.countRiskLevelsByAccount(accountId).stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> (Long) row[1]));
    }

    @Override
    public Map<String, Long> getRiskLevelDistributionByProduct(String productId) {
        return riskAssessmentRepository.countRiskLevelsByProduct(productId).stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> (Long) row[1]));
    }

    @Override
    public boolean checkAccountTradingLimit(String accountId, BigDecimal amount) {
        LocalDateTime startOfDay = LocalDateTime.now().with(LocalTime.MIN);
        BigDecimal dailyTotal = riskAssessmentRepository.sumDailyOrderAmount(accountId, startOfDay);
        
        // TODO: 从配置中获取日交易限额
        BigDecimal dailyLimit = new BigDecimal("1000000");
        return dailyTotal.add(amount).compareTo(dailyLimit) <= 0;
    }

    @Override
    public boolean checkProductTradingLimit(String productId, BigDecimal amount) {
        // TODO: 实现产品交易限额检查
        return true;
    }

    @Override
    public int calculateAccountRiskScore(String accountId) {
        // TODO: 实现账户风险分数计算
        return 50;
    }

    @Override
    public int calculateProductRiskScore(String productId) {
        // TODO: 实现产品风险分数计算
        return 50;
    }

    @Override
    @Transactional
    public RiskAssessment updateAssessmentStatus(Long assessmentId, AssessmentStatus status,
                                                String remarks) {
        var assessment = riskAssessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new BusinessException("Risk assessment not found"));

        assessment.setAssessmentStatus(status);
        assessment.setRemarks(remarks);
        assessment.setCompletionTime(LocalDateTime.now());

        return riskAssessmentRepository.save(assessment);
    }

    @Override
    public List<RiskAssessment> getPendingComplianceChecks() {
        return riskAssessmentRepository.findPendingComplianceChecks();
    }

    @Override
    public BigDecimal getAccountDailyOrderAmount(String accountId) {
        LocalDateTime startOfDay = LocalDateTime.now().with(LocalTime.MIN);
        return riskAssessmentRepository.sumDailyOrderAmount(accountId, startOfDay);
    }

    /**
     * 计算订单风险分数
     */
    private int calculateOrderRiskScore(RiskAssessment assessment) {
        // TODO: 实现订单风险分数计算
        // 1. 检查订单金额
        // 2. 检查账户风险等级
        // 3. 检查产品风险等级
        // 4. 检查历史交易记录
        return 50;
    }

    /**
     * 计算持仓风险分数
     */
    private int calculatePositionRiskScore(RiskAssessment assessment) {
        // TODO: 实现持仓风险分数计算
        // 1. 检查持仓市值
        // 2. 检查持仓集中度
        // 3. 检查市场波动性
        // 4. 检查止损线
        return 50;
    }
}