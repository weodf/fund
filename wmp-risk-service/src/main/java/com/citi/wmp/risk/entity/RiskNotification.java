package com.citi.wmp.risk.entity;

import com.citi.wmp.common.entity.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 风险通知实体类
 *
 * @author Wealth Management Platform Team
 */
@Entity
@Table(name = "risk_notifications", indexes = {
        @Index(name = "idx_user_id", columnList = "user_id"),
        @Index(name = "idx_account_id", columnList = "account_id"),
        @Index(name = "idx_notification_type", columnList = "notification_type"),
        @Index(name = "idx_priority", columnList = "priority"),
        @Index(name = "idx_status", columnList = "status"),
        @Index(name = "idx_created_at", columnList = "created_at"),
        @Index(name = "idx_scheduled_time", columnList = "scheduled_time")
})
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Comment("风险通知表")
public class RiskNotification extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("通知ID")
    private Long id;

    @Column(name = "user_id", nullable = false)
    @NotNull(message = "用户ID不能为空")
    @Comment("接收用户ID")
    private Long userId;

    @Column(name = "account_id")
    @Comment("关联账户ID")
    private Long accountId;

    @Column(name = "risk_assessment_id")
    @Comment("关联风险评估ID")
    private Long riskAssessmentId;

    @Column(name = "risk_monitoring_id")
    @Comment("关联风险监控ID")
    private Long riskMonitoringId;

    @Column(name = "notification_type", nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    @NotNull(message = "通知类型不能为空")
    @Comment("通知类型")
    private NotificationType notificationType;

    @Column(name = "priority", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    @NotNull(message = "优先级不能为空")
    @Comment("通知优先级")
    private Priority priority;

    @Column(name = "title", nullable = false, length = 200)
    @NotBlank(message = "通知标题不能为空")
    @Comment("通知标题")
    private String title;

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    @NotBlank(message = "通知内容不能为空")
    @Comment("通知内容")
    private String content;

    @Column(name = "summary", length = 500)
    @Comment("通知摘要")
    private String summary;

    @ElementCollection
    @CollectionTable(name = "risk_notification_channels", 
                    joinColumns = @JoinColumn(name = "notification_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "channel")
    @Comment("通知渠道")
    private List<NotificationChannel> channels;

    @ElementCollection
    @CollectionTable(name = "risk_notification_recipients", 
                    joinColumns = @JoinColumn(name = "notification_id"))
    @Column(name = "recipient")
    @Comment("通知接收人")
    private List<String> recipients;

    @ElementCollection
    @CollectionTable(name = "risk_notification_metadata", 
                    joinColumns = @JoinColumn(name = "notification_id"))
    @MapKeyColumn(name = "meta_key")
    @Column(name = "meta_value")
    @Comment("通知元数据")
    private Map<String, String> metadata;

    @Column(name = "template_id", length = 100)
    @Comment("通知模板ID")
    private String templateId;

    @ElementCollection
    @CollectionTable(name = "risk_notification_variables", 
                    joinColumns = @JoinColumn(name = "notification_id"))
    @MapKeyColumn(name = "variable_name")
    @Column(name = "variable_value")
    @Comment("模板变量")
    private Map<String, String> templateVariables;

    @Column(name = "scheduled_time")
    @Comment("计划发送时间")
    private LocalDateTime scheduledTime;

    @Column(name = "sent_time")
    @Comment("实际发送时间")
    private LocalDateTime sentTime;

    @Column(name = "status", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    @NotNull(message = "状态不能为空")
    @Comment("通知状态")
    private NotificationStatus status;

    @Column(name = "retry_count")
    @Comment("重试次数")
    private Integer retryCount = 0;

    @Column(name = "max_retry_count")
    @Comment("最大重试次数")
    private Integer maxRetryCount = 3;

    @Column(name = "next_retry_time")
    @Comment("下次重试时间")
    private LocalDateTime nextRetryTime;

    @Column(name = "delivery_status", length = 20)
    @Enumerated(EnumType.STRING)
    @Comment("投递状态")
    private DeliveryStatus deliveryStatus;

    @ElementCollection
    @CollectionTable(name = "risk_notification_delivery_results", 
                    joinColumns = @JoinColumn(name = "notification_id"))
    @MapKeyColumn(name = "channel")
    @Column(name = "result")
    @Comment("各渠道投递结果")
    private Map<String, String> deliveryResults;

    @Column(name = "read_time")
    @Comment("阅读时间")
    private LocalDateTime readTime;

    @Column(name = "acknowledged_time")
    @Comment("确认时间")
    private LocalDateTime acknowledgedTime;

    @Column(name = "acknowledged_by")
    @Comment("确认人ID")
    private Long acknowledgedBy;

    @Column(name = "action_taken")
    @Comment("是否已采取行动")
    private Boolean actionTaken;

    @Column(name = "action_time")
    @Comment("行动时间")
    private LocalDateTime actionTime;

    @Column(name = "action_description", columnDefinition = "TEXT")
    @Comment("行动描述")
    private String actionDescription;

    @Column(name = "expires_at")
    @Comment("过期时间")
    private LocalDateTime expiresAt;

    @Column(name = "category", length = 50)
    @Comment("通知分类")
    private String category;

    @Column(name = "tags", length = 500)
    @Comment("通知标签")
    private String tags;

    @Column(name = "source_system", length = 100)
    @Comment("来源系统")
    private String sourceSystem;

    @Column(name = "correlation_id", length = 100)
    @Comment("关联ID")
    private String correlationId;

    @Column(name = "error_message", columnDefinition = "TEXT")
    @Comment("错误信息")
    private String errorMessage;

    @Column(name = "remarks", columnDefinition = "TEXT")
    @Comment("备注")
    private String remarks;

    /**
     * 通知类型枚举
     */
    public enum NotificationType {
        RISK_ASSESSMENT_ALERT("风险评估预警"),
        RISK_LEVEL_CHANGE("风险等级变更"),
        THRESHOLD_BREACH("阈值突破"),
        POSITION_CONCENTRATION("持仓集中度预警"),
        MARKET_VOLATILITY("市场波动预警"),
        CREDIT_RISK_ALERT("信用风险预警"),
        LIQUIDITY_RISK_ALERT("流动性风险预警"),
        OPERATIONAL_RISK_ALERT("操作风险预警"),
        COMPLIANCE_ALERT("合规预警"),
        SYSTEM_ALERT("系统预警"),
        PERIODIC_REPORT("定期报告"),
        EMERGENCY_NOTIFICATION("紧急通知");

        private final String description;

        NotificationType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 优先级枚举
     */
    public enum Priority {
        LOW("低", 1),
        NORMAL("普通", 2),
        HIGH("高", 3),
        URGENT("紧急", 4),
        CRITICAL("严重", 5);

        private final String description;
        private final int level;

        Priority(String description, int level) {
            this.description = description;
            this.level = level;
        }

        public String getDescription() {
            return description;
        }

        public int getLevel() {
            return level;
        }
    }

    /**
     * 通知渠道枚举
     */
    public enum NotificationChannel {
        EMAIL("邮件"),
        SMS("短信"),
        PUSH("推送"),
        SYSTEM("系统内"),
        WECHAT("微信"),
        PHONE("电话"),
        WEBHOOK("Webhook");

        private final String description;

        NotificationChannel(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 通知状态枚举
     */
    public enum NotificationStatus {
        PENDING("待发送"),
        SCHEDULED("已调度"),
        SENDING("发送中"),
        SENT("已发送"),
        DELIVERED("已投递"),
        READ("已阅读"),
        ACKNOWLEDGED("已确认"),
        FAILED("发送失败"),
        EXPIRED("已过期"),
        CANCELLED("已取消");

        private final String description;

        NotificationStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 投递状态枚举
     */
    public enum DeliveryStatus {
        SUCCESS("成功"),
        PARTIAL_SUCCESS("部分成功"),
        FAILED("失败"),
        RETRY("重试中");

        private final String description;

        DeliveryStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    // 业务方法

    /**
     * 检查是否为高优先级通知
     */
    public boolean isHighPriority() {
        return priority == Priority.HIGH || priority == Priority.URGENT || priority == Priority.CRITICAL;
    }

    /**
     * 检查是否为紧急通知
     */
    public boolean isUrgent() {
        return priority == Priority.URGENT || priority == Priority.CRITICAL;
    }

    /**
     * 检查是否已发送
     */
    public boolean isSent() {
        return sentTime != null && (status == NotificationStatus.SENT || 
                                   status == NotificationStatus.DELIVERED ||
                                   status == NotificationStatus.READ ||
                                   status == NotificationStatus.ACKNOWLEDGED);
    }

    /**
     * 检查是否已阅读
     */
    public boolean isRead() {
        return readTime != null;
    }

    /**
     * 检查是否已确认
     */
    public boolean isAcknowledged() {
        return acknowledgedTime != null;
    }

    /**
     * 检查是否已过期
     */
    public boolean isExpired() {
        return expiresAt != null && expiresAt.isBefore(LocalDateTime.now());
    }

    /**
     * 检查是否需要重试
     */
    public boolean needsRetry() {
        return status == NotificationStatus.FAILED && 
               retryCount < maxRetryCount &&
               (nextRetryTime == null || nextRetryTime.isBefore(LocalDateTime.now()));
    }

    /**
     * 检查是否可以发送
     */
    public boolean canSend() {
        return !isExpired() && 
               (status == NotificationStatus.PENDING || status == NotificationStatus.SCHEDULED) &&
               (scheduledTime == null || scheduledTime.isBefore(LocalDateTime.now()));
    }

    /**
     * 增加重试次数
     */
    public void incrementRetryCount() {
        this.retryCount = (this.retryCount == null ? 0 : this.retryCount) + 1;
    }

    /**
     * 检查是否达到最大重试次数
     */
    public boolean hasReachedMaxRetries() {
        return retryCount != null && retryCount >= maxRetryCount;
    }

    /**
     * 获取模板变量值
     */
    public String getTemplateVariable(String variableName) {
        return templateVariables != null ? templateVariables.get(variableName) : null;
    }

    /**
     * 获取元数据值
     */
    public String getMetadata(String key) {
        return metadata != null ? metadata.get(key) : null;
    }

    /**
     * 获取渠道投递结果
     */
    public String getDeliveryResult(String channel) {
        return deliveryResults != null ? deliveryResults.get(channel) : null;
    }

    /**
     * 检查是否包含指定渠道
     */
    public boolean hasChannel(NotificationChannel channel) {
        return channels != null && channels.contains(channel);
    }

    /**
     * 检查是否已采取行动
     */
    public boolean hasActionTaken() {
        return Boolean.TRUE.equals(actionTaken);
    }

    /**
     * 计算发送延迟（分钟）
     */
    public long getSendDelayMinutes() {
        if (sentTime == null || scheduledTime == null) {
            return 0;
        }
        return java.time.temporal.ChronoUnit.MINUTES.between(scheduledTime, sentTime);
    }

    /**
     * 计算阅读延迟（分钟）
     */
    public long getReadDelayMinutes() {
        if (readTime == null || sentTime == null) {
            return -1; // 未阅读
        }
        return java.time.temporal.ChronoUnit.MINUTES.between(sentTime, readTime);
    }

    /**
     * 计算确认延迟（分钟）
     */
    public long getAcknowledgmentDelayMinutes() {
        if (acknowledgedTime == null || sentTime == null) {
            return -1; // 未确认
        }
        return java.time.temporal.ChronoUnit.MINUTES.between(sentTime, acknowledgedTime);
    }

    /**
     * 检查通知状态是否为最终状态
     */
    public boolean isFinalStatus() {
        return status == NotificationStatus.ACKNOWLEDGED || 
               status == NotificationStatus.EXPIRED || 
               status == NotificationStatus.CANCELLED ||
               (status == NotificationStatus.FAILED && hasReachedMaxRetries());
    }

    /**
     * 获取通知摘要
     */
    public String getNotificationSummary() {
        return String.format("类型: %s, 优先级: %s, 状态: %s, 接收人: %d",
                notificationType.getDescription(),
                priority.getDescription(),
                status.getDescription(),
                recipients != null ? recipients.size() : 0);
    }

    /**
     * 检查是否为风险预警通知
     */
    public boolean isRiskAlert() {
        return notificationType == NotificationType.RISK_ASSESSMENT_ALERT ||
               notificationType == NotificationType.THRESHOLD_BREACH ||
               notificationType == NotificationType.POSITION_CONCENTRATION ||
               notificationType == NotificationType.MARKET_VOLATILITY ||
               notificationType == NotificationType.CREDIT_RISK_ALERT ||
               notificationType == NotificationType.LIQUIDITY_RISK_ALERT ||
               notificationType == NotificationType.OPERATIONAL_RISK_ALERT;
    }
}