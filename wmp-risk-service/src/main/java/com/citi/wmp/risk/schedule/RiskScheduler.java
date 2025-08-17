package com.citi.wmp.risk.schedule;

import com.citi.wmp.risk.service.RiskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 风险服务定时任务
 */
@Slf4j
@Component
@EnableScheduling
@RequiredArgsConstructor
public class RiskScheduler {

    private final RiskService riskService;

    /**
     * 处理待处理的风险评估
     * 每5分钟执行一次
     */
    @Scheduled(fixedRate = 300000)
    public void processPendingAssessments() {
        log.info("Start processing pending risk assessments");
        try {
            int count = riskService.processPendingAssessments();
            log.info("Processed {} pending risk assessments", count);
        } catch (Exception e) {
            log.error("Failed to process pending risk assessments", e);
        }
    }

    /**
     * 清理过期的风险评估
     * 每小时执行一次
     */
    @Scheduled(cron = "0 0 * * * *")
    public void cleanupStaleAssessments() {
        log.info("Start cleaning up stale risk assessments");
        try {
            LocalDateTime cutoffTime = LocalDateTime.now().minusHours(24);
            int count = riskService.cleanupStaleAssessments(cutoffTime);
            log.info("Cleaned up {} stale risk assessments", count);
        } catch (Exception e) {
            log.error("Failed to cleanup stale risk assessments", e);
        }
    }

    /**
     * 处理待合规检查的评估
     * 每分钟执行一次
     */
    @Scheduled(fixedRate = 60000)
    public void processComplianceChecks() {
        log.info("Start processing compliance checks");
        try {
            var assessments = riskService.getPendingComplianceChecks();
            log.info("Found {} pending compliance checks", assessments.size());

            int processedCount = 0;
            for (var assessment : assessments) {
                try {
                    riskService.performComplianceCheck(assessment.getId());
                    processedCount++;
                } catch (Exception e) {
                    log.error("Failed to process compliance check: {}", assessment.getId(), e);
                }
            }
            log.info("Processed {} compliance checks", processedCount);
        } catch (Exception e) {
            log.error("Failed to process compliance checks", e);
        }
    }

    /**
     * 检查高风险评估
     * 每30分钟执行一次
     */
    @Scheduled(fixedRate = 1800000)
    public void checkHighRiskAssessments() {
        log.info("Start checking high risk assessments");
        try {
            var assessments = riskService.getHighRiskAssessments(80);
            log.info("Found {} high risk assessments", assessments.size());
            // TODO: 发送高风险通知
        } catch (Exception e) {
            log.error("Failed to check high risk assessments", e);
        }
    }
}