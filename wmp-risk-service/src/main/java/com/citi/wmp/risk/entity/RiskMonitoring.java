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
 * 风险监控实体类
 *
 * @author Wealth Management Platform Team
 */
@Entity
@Table(name = "risk_monitoring", indexes = {
        @Index(name = "idx_account_id", columnList = "account_id"),
        @Index(name = "idx_user_id", columnList = "user_id"),
        @Index(name = "idx_monitoring_date", columnList = "monitoring_date"),
        @Index(name = "idx_alert_level", columnList = "alert_level"),
        @Index(name = "idx_status", columnList = "status"),
        @Index(name = "idx_monitoring_type", columnList = "monitoring_type")
})
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Comment("风险监控表")
public class RiskMonitoring extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("监控ID")
    private Long id;

    @Column(name = "account_id", nullable = false)
    @NotNull(message = "账户ID不能为空")
    @Comment("关联账户ID")
    private Long accountId;

    @Column(name = "user_id", nullable = false)
    @NotNull(message = "用户ID不能为空")
    @Comment("关联用户ID")
    private Long userId;

    @Column(name = "monitoring_type", nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    @NotNull(message = "监控类型不能为空")
    @Comment("监控类型")
    private MonitoringType monitoringType;

    @Column(name = "monitoring_date", nullable = false)
    @NotNull(message = "监控日期不能为空")
    @Comment("监控日期")
    private LocalDateTime monitoringDate;

    @Column(name = "alert_level", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    @NotNull(message = "预警级别不能为空")
    @Comment("预警级别")
    private AlertLevel alertLevel;

    @Column(name = "risk_indicator", nullable = false, length = 100)
    @NotBlank(message = "风险指标不能为空")
    @Comment("风险指标名称")
    private String riskIndicator;

    @Column(name = "current_value", nullable = false, precision = 20, scale = 6)
    @NotNull(message = "当前值不能为空")
    @Comment("当前指标值")
    private BigDecimal currentValue;

    @Column(name = "threshold_value", nullable = false, precision = 20, scale = 6)
    @NotNull(message = "阈值不能为空")
    @Comment("预警阈值")
    private BigDecimal thresholdValue;

    @Column(name = "deviation_rate", precision = 8, scale = 4)
    @Comment("偏离率")
    private BigDecimal deviationRate;

    @Column(name = "previous_value", precision = 20, scale = 6)
    @Comment("前一次值")
    private BigDecimal previousValue;

    @Column(name = "change_rate", precision = 8, scale = 4)
    @Comment("变化率")
    private BigDecimal changeRate;

    @ElementCollection
    @CollectionTable(name = "risk_monitoring_metrics", 
                    joinColumns = @JoinColumn(name = "monitoring_id"))
    @MapKeyColumn(name = "metric_name")
    @Column(name = "metric_value")
    @Comment("相关指标")
    private Map<String, BigDecimal> relatedMetrics;

    @Column(name = "trigger_condition", length = 500)
    @Comment("触发条件")
    private String triggerCondition;

    @Column(name = "risk_description", columnDefinition = "TEXT")
    @Comment("风险描述")
    private String riskDescription;

    @Column(name = "impact_assessment", columnDefinition = "TEXT")
    @Comment("影响评估")
    private String impactAssessment;

    @Column(name = "recommended_actions", columnDefinition = "TEXT")
    @Comment("建议措施")
    private String recommendedActions;

    @Column(name = "status", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    @NotNull(message = "状态不能为空")
    @Comment("监控状态")
    private MonitoringStatus status;

    @Column(name = "acknowledged")
    @Comment("是否已确认")
    private Boolean acknowledged;

    @Column(name = "acknowledged_by")
    @Comment("确认人ID")
    private Long acknowledgedBy;

    @Column(name = "acknowledged_at")
    @Comment("确认时间")
    private LocalDateTime acknowledgedAt;

    @Column(name = "resolved")
    @Comment("是否已解决")
    private Boolean resolved;

    @Column(name = "resolved_by")
    @Comment("解决人ID")
    private Long resolvedBy;

    @Column(name = "resolved_at")
    @Comment("解决时间")
    private LocalDateTime resolvedAt;

    @Column(name = "resolution_notes", columnDefinition = "TEXT")
    @Comment("解决说明")
    private String resolutionNotes;

    @Column(name = "escalated")
    @Comment("是否已升级")
    private Boolean escalated;

    @Column(name = "escalated_to")
    @Comment("升级至")
    private Long escalatedTo;

    @Column(name = "escalated_at")
    @Comment("升级时间")
    private LocalDateTime escalatedAt;

    @Column(name = "escalation_reason", length = 500)
    @Comment("升级原因")
    private String escalationReason;

    @Column(name = "notification_sent")
    @Comment("是否已发送通知")
    private Boolean notificationSent;

    @Column(name = "notification_channels", length = 200)
    @Comment("通知渠道")
    private String notificationChannels;

    @Column(name = "auto_resolved")
    @Comment("是否自动解决")
    private Boolean autoResolved;

    @Column(name = "monitoring_rule_id")
    @Comment("监控规则ID")
    private Long monitoringRuleId;

    @Column(name = "data_source", length = 100)
    @Comment("数据来源")
    private String dataSource;

    @Column(name = "calculation_method", length = 200)
    @Comment("计算方法")
    private String calculationMethod;

    @Column(name = "remarks", columnDefinition = "TEXT")
    @Comment("备注")
    private String remarks;

    /**
     * 监控类型枚举
     */
    public enum MonitoringType {
        REAL_TIME("实时监控"),
        BATCH("批量监控"),
        SCHEDULED("定时监控"),
        EVENT_DRIVEN("事件驱动"),
        MANUAL("手动监控");

        private final String description;

        MonitoringType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 预警级别枚举
     */
    public enum AlertLevel {
        INFO("信息", 1),
        WARNING("警告", 2),
        CRITICAL("严重", 3),
        EMERGENCY("紧急", 4);

        private final String description;
        private final int level;

        AlertLevel(String description, int level) {
            this.description = description;
            this.level = level;
        }

        public String getDescription() {
            return description;
        }

        public int getLevel() {
            return level;
        }

        public static AlertLevel fromDeviationRate(BigDecimal deviationRate) {
            BigDecimal absDeviation = deviationRate.abs();
            if (absDeviation.compareTo(BigDecimal.valueOf(0.5)) >= 0) {
                return EMERGENCY;
            } else if (absDeviation.compareTo(BigDecimal.valueOf(0.3)) >= 0) {
                return CRITICAL;
            } else if (absDeviation.compareTo(BigDecimal.valueOf(0.1)) >= 0) {
                return WARNING;
            } else {
                return INFO;
            }
        }
    }

    /**
     * 监控状态枚举
     */
    public enum MonitoringStatus {
        ACTIVE("活跃"),
        ACKNOWLEDGED("已确认"),
        RESOLVED("已解决"),
        ESCALATED("已升级"),
        CLOSED("已关闭"),
        SUPPRESSED("已抑制");

        private final String description;

        MonitoringStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    // 业务方法

    /**
     * 检查是否为高级别预警
     */
    public boolean isHighLevelAlert() {
        return alertLevel == AlertLevel.CRITICAL || alertLevel == AlertLevel.EMERGENCY;
    }

    /**
     * 检查是否需要立即处理
     */
    public boolean requiresImmediateAction() {
        return alertLevel == AlertLevel.EMERGENCY && !Boolean.TRUE.equals(acknowledged);
    }

    /**
     * 检查是否已确认
     */
    public boolean isAcknowledged() {
        return Boolean.TRUE.equals(acknowledged);
    }

    /**
     * 检查是否已解决
     */
    public boolean isResolved() {
        return Boolean.TRUE.equals(resolved);
    }

    /**
     * 检查是否已升级
     */
    public boolean isEscalated() {
        return Boolean.TRUE.equals(escalated);
    }

    /**
     * 检查是否需要升级
     */
    public boolean needsEscalation() {
        if (isResolved() || isEscalated()) {
            return false;
        }
        
        // 紧急级别超过30分钟未确认需要升级
        if (alertLevel == AlertLevel.EMERGENCY && !isAcknowledged()) {
            return monitoringDate.plusMinutes(30).isBefore(LocalDateTime.now());
        }
        
        // 严重级别超过2小时未解决需要升级
        if (alertLevel == AlertLevel.CRITICAL && isAcknowledged() && !isResolved()) {
            return acknowledgedAt.plusHours(2).isBefore(LocalDateTime.now());
        }
        
        return false;
    }

    /**
     * 计算偏离率
     */
    public void calculateDeviationRate() {
        if (thresholdValue != null && thresholdValue.compareTo(BigDecimal.ZERO) != 0) {
            this.deviationRate = currentValue.subtract(thresholdValue)
                    .divide(thresholdValue, 4, BigDecimal.ROUND_HALF_UP);
        }
    }

    /**
     * 计算变化率
     */
    public void calculateChangeRate() {
        if (previousValue != null && previousValue.compareTo(BigDecimal.ZERO) != 0) {
            this.changeRate = currentValue.subtract(previousValue)
                    .divide(previousValue, 4, BigDecimal.ROUND_HALF_UP);
        }
    }

    /**
     * 检查是否超过阈值
     */
    public boolean isThresholdExceeded() {
        return currentValue.compareTo(thresholdValue) > 0;
    }

    /**
     * 获取相关指标值
     */
    public BigDecimal getRelatedMetricValue(String metricName) {
        return relatedMetrics != null ? relatedMetrics.get(metricName) : BigDecimal.ZERO;
    }

    /**
     * 检查是否为实时监控
     */
    public boolean isRealTimeMonitoring() {
        return monitoringType == MonitoringType.REAL_TIME;
    }

    /**
     * 检查是否已发送通知
     */
    public boolean isNotificationSent() {
        return Boolean.TRUE.equals(notificationSent);
    }

    /**
     * 检查是否为自动解决
     */
    public boolean isAutoResolved() {
        return Boolean.TRUE.equals(autoResolved);
    }

    /**
     * 获取监控持续时间（分钟）
     */
    public long getMonitoringDurationMinutes() {
        LocalDateTime endTime = resolvedAt != null ? resolvedAt : LocalDateTime.now();
        return java.time.temporal.ChronoUnit.MINUTES.between(monitoringDate, endTime);
    }

    /**
     * 获取确认延迟时间（分钟）
     */
    public long getAcknowledgmentDelayMinutes() {
        if (acknowledgedAt == null) {
            return java.time.temporal.ChronoUnit.MINUTES.between(monitoringDate, LocalDateTime.now());
        }
        return java.time.temporal.ChronoUnit.MINUTES.between(monitoringDate, acknowledgedAt);
    }

    /**
     * 获取解决延迟时间（分钟）
     */
    public long getResolutionDelayMinutes() {
        if (resolvedAt == null) {
            return -1; // 未解决
        }
        return java.time.temporal.ChronoUnit.MINUTES.between(monitoringDate, resolvedAt);
    }

    /**
     * 检查监控状态是否为最终状态
     */
    public boolean isFinalStatus() {
        return status == MonitoringStatus.RESOLVED || 
               status == MonitoringStatus.CLOSED || 
               status == MonitoringStatus.SUPPRESSED;
    }

    /**
     * 获取监控摘要
     */
    public String getMonitoringSummary() {
        return String.format("指标: %s, 当前值: %s, 阈值: %s, 级别: %s, 状态: %s",
                riskIndicator,
                currentValue,
                thresholdValue,
                alertLevel.getDescription(),
                status.getDescription());
    }
}