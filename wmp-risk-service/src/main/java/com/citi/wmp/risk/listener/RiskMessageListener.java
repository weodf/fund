package com.citi.wmp.risk.listener;

import com.citi.wmp.common.event.OrderEvent;
import com.citi.wmp.common.event.PositionEvent;
import com.citi.wmp.risk.model.RiskAssessment.AssessmentType;
import com.citi.wmp.risk.service.RiskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * 风险服务消息监听器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RiskMessageListener {

    private final RiskService riskService;

    private static final String ORDER_RISK_TOPIC = "wmp.risk.order";
    private static final String POSITION_RISK_TOPIC = "wmp.risk.position";
    private static final String COMPLIANCE_TOPIC = "wmp.risk.compliance";

    /**
     * 处理订单风险评估请求
     */
    @KafkaListener(topics = ORDER_RISK_TOPIC)
    public void handleOrderRiskAssessment(OrderEvent event) {
        log.info("Received order risk assessment request: {}", event);
        try {
            var assessment = riskService.createRiskAssessment(
                    event.getOrderNo(),
                    event.getAccountId(),
                    event.getProductId(),
                    AssessmentType.ORDER_RISK,
                    event.getAmount());

            riskService.performRiskAssessment(assessment.getId());
        } catch (Exception e) {
            log.error("Failed to process order risk assessment: {}", event, e);
            throw e; // 重新抛出异常，触发消息重试机制
        }
    }

    /**
     * 处理持仓风险评估请求
     */
    @KafkaListener(topics = POSITION_RISK_TOPIC)
    public void handlePositionRiskAssessment(PositionEvent event) {
        log.info("Received position risk assessment request: {}", event);
        try {
            var assessment = riskService.createRiskAssessment(
                    event.getPositionId(),
                    event.getAccountId(),
                    event.getProductId(),
                    AssessmentType.POSITION_RISK,
                    event.getMarketValue());

            riskService.performRiskAssessment(assessment.getId());
        } catch (Exception e) {
            log.error("Failed to process position risk assessment: {}", event, e);
            throw e; // 重新抛出异常，触发消息重试机制
        }
    }

    /**
     * 处理合规检查请求
     */
    @KafkaListener(topics = COMPLIANCE_TOPIC)
    public void handleComplianceCheck(OrderEvent event) {
        log.info("Received compliance check request: {}", event);
        try {
            var assessment = riskService.createRiskAssessment(
                    event.getOrderNo(),
                    event.getAccountId(),
                    event.getProductId(),
                    AssessmentType.COMPLIANCE_CHECK,
                    event.getAmount());

            riskService.performComplianceCheck(assessment.getId());
        } catch (Exception e) {
            log.error("Failed to process compliance check: {}", event, e);
            throw e; // 重新抛出异常，触发消息重试机制
        }
    }
}