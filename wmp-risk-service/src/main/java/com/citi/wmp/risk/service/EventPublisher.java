package com.citi.wmp.risk.service;

import com.citi.wmp.common.event.RiskAssessmentEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * 事件发布服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EventPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    private static final String RISK_ASSESSMENT_RESULT_TOPIC = "wmp.risk.assessment.result";

    /**
     * 发布风险评估结果事件
     */
    public void publishRiskAssessmentResult(RiskAssessmentEvent event) {
        try {
            String message = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(RISK_ASSESSMENT_RESULT_TOPIC, event.getAssessmentId(), message)
                    .addCallback(
                            result -> log.info("Successfully sent risk assessment result: {}", event),
                            ex -> log.error("Failed to send risk assessment result: {}", event, ex)
                    );
        } catch (Exception e) {
            log.error("Failed to serialize risk assessment result: {}", event, e);
            throw new RuntimeException("Failed to publish risk assessment result", e);
        }
    }
}