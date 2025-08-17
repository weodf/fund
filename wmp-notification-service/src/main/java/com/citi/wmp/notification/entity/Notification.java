package com.citi.wmp.notification.entity;

import com.citi.wmp.common.entity.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 通知实体类
 *
 * @author Wealth Management Platform Team
 */
@Entity
@Table(name = "notifications", indexes = {
    @Index(name = "idx_user_id", columnList = "user_id"),
    @Index(name = "idx_type_priority", columnList = "notification_type, priority"),
    @Index(name = "idx_status_created", columnList = "status, created_date"),
    @Index(name = "idx_scheduled_time", columnList = "scheduled_send_time"),
    @Index(name = "idx_category_tags", columnList = "category, tags")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@EqualsAndHashCode(callSuper = true)
public class Notification extends BaseEntity {

    /**
     * 通知ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 用户ID
     */
    @NotNull
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 关联账户ID
     */
    @Column(name = "account_id")
    private Long accountId;

    /**
     * 关联风险评估ID
     */
    @Column(name = "risk_assessment_id")
    private Long riskAssessmentId;

    /**
     * 关联风险监控ID
     */
    @Column(name = "risk_monitoring_id")
    private Long riskMonitoringId;

    /**
     * 通知类型
     */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "notification_type", nullable = false, length = 50)
    private NotificationType notificationType;

    /**
     * 优先级
     */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, length = 20)
    private Priority priority;

    /**
     * 通知标题
     */
    @NotBlank
    @Size(max = 200)
    @Column(name = "title", nullable = false, length = 200)
    private String title;

    /**
     * 通知内容
     */
    @NotBlank
    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    /**
     * 通知摘要
     */
    @Size(max = 500)
    @Column(name = "summary", length = 500)
    private String summary;

    /**
     * 通知渠道（多个渠道用逗号分隔）
     */
    @NotBlank
    @Column(name = "channels", nullable = false, length = 100)
    private String channels;

    /**
     * 接收人信息（JSON格式）
     */
    @Column(name = "recipients", columnDefinition = "JSON")
    private String recipients;

    /**
     * 元数据（JSON格式）
     */
    @Column(name = "metadata", columnDefinition = "JSON")
    private String metadata;

    /**
     * 模板ID
     */
    @Column(name = "template_id", length = 50)
    private String templateId;

    /**
     * 模板变量（JSON格式）
     */
    @Column(name = "template_variables", columnDefinition = "JSON")
    private String templateVariables;

    /**
     * 计划发送时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "scheduled_send_time")
    private LocalDateTime scheduledSendTime;

    /**
     * 实际发送时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "actual_send_time")
    private LocalDateTime actualSendTime;

    /**
     * 通知状态
     */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private NotificationStatus status = NotificationStatus.PENDING;

    /**
     * 重试次数
     */
    @Min(0)
    @Column(name = "retry_count", nullable = false)
    private Integer retryCount = 0;

    /**
     * 最大重试次数
     */
    @Min(0)
    @Column(name = "max_retry_count", nullable = false)
    private Integer maxRetryCount = 3;

    /**
     * 下次重试时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "next_retry_time")
    private LocalDateTime nextRetryTime;

    /**
     * 投递状态（JSON格式，记录各渠道投递结果）
     */
    @Column(name = "delivery_status", columnDefinition = "JSON")
    private String deliveryStatus;

    /**
     * 各渠道投递结果（JSON格式）
     */
    @Column(name = "channel_results", columnDefinition = "JSON")
    private String channelResults;

    /**
     * 阅读时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "read_time")
    private LocalDateTime readTime;

    /**
     * 确认时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "acknowledged_time")
    private LocalDateTime acknowledgedTime;

    /**
     * 确认人ID
     */
    @Column(name = "acknowledged_by")
    private Long acknowledgedBy;

    /**
     * 是否已采取行动
     */
    @Column(name = "action_taken", nullable = false)
    private Boolean actionTaken = false;

    /**
     * 行动时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "action_time")
    private LocalDateTime actionTime;

    /**
     * 行动描述
     */
    @Size(max = 500)
    @Column(name = "action_description", length = 500)
    private String actionDescription;

    /**
     * 过期时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "expiry_time")
    private LocalDateTime expiryTime;

    /**
     * 通知分类
     */
    @Size(max = 50)
    @Column(name = "category", length = 50)
    private String category;

    /**
     * 标签（多个标签用逗号分隔）
     */
    @Size(max = 200)
    @Column(name = "tags", length = 200)
    private String tags;

    /**
     * 来源系统
     */
    @Size(max = 50)
    @Column(name = "source_system", length = 50)
    private String sourceSystem;

    /**
     * 关联ID（业务关联ID）
     */
    @Size(max = 100)
    @Column(name = "correlation_id", length = 100)
    private String correlationId;

    /**
     * 错误信息
     */
    @Size(max = 1000)
    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    /**
     * 备注
     */
    @Size(max = 500)
    @Column(name = "remarks", length = 500)
    private String remarks;

    /**
     * 创建时间
     */
    @CreatedDate
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "created_date", nullable = false, updatable = false)
    private LocalDateTime createdDate;

    /**
     * 更新时间
     */
    @LastModifiedDate
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "last_modified_date")
    private LocalDateTime lastModifiedDate;

    /**
     * 通知类型枚举
     */
    public enum NotificationType {
        RISK_ALERT,           // 风险预警
        ACCOUNT_NOTIFICATION, // 账户通知
        TRADE_CONFIRMATION,   // 交易确认
        SYSTEM_ANNOUNCEMENT,  // 系统公告
        MARKETING_MESSAGE,    // 营销消息
        SECURITY_ALERT,       // 安全警报
        MAINTENANCE_NOTICE,   // 维护通知
        COMPLIANCE_NOTICE,    // 合规通知
        PERFORMANCE_REPORT,   // 绩效报告
        CUSTOM_MESSAGE        // 自定义消息
    }

    /**
     * 优先级枚举
     */
    public enum Priority {
        LOW,     // 低优先级
        MEDIUM,  // 中优先级
        HIGH,    // 高优先级
        URGENT   // 紧急
    }

    /**
     * 通知状态枚举
     */
    public enum NotificationStatus {
        PENDING,    // 待发送
        SENDING,    // 发送中
        SENT,       // 已发送
        DELIVERED,  // 已投递
        READ,       // 已阅读
        FAILED,     // 发送失败
        CANCELLED,  // 已取消
        EXPIRED     // 已过期
    }

    /**
     * 通知渠道枚举
     */
    public enum NotificationChannel {
        EMAIL,     // 邮件
        SMS,       // 短信
        PUSH,      // 推送
        WEBSOCKET, // WebSocket
        WECHAT,    // 微信
        IN_APP     // 应用内通知
    }

    // 业务方法

    /**
     * 检查是否为高优先级通知
     */
    public boolean isHighPriority() {
        return priority == Priority.HIGH || priority == Priority.URGENT;
    }

    /**
     * 检查是否为紧急通知
     */
    public boolean isUrgent() {
        return priority == Priority.URGENT;
    }

    /**
     * 检查是否已发送
     */
    public boolean isSent() {
        return status == NotificationStatus.SENT || 
               status == NotificationStatus.DELIVERED || 
               status == NotificationStatus.READ;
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
        return expiryTime != null && LocalDateTime.now().isAfter(expiryTime);
    }

    /**
     * 检查是否需要重试
     */
    public boolean needsRetry() {
        return status == NotificationStatus.FAILED && 
               retryCount < maxRetryCount && 
               !isExpired();
    }

    /**
     * 检查是否可以发送
     */
    public boolean canSend() {
        return status == NotificationStatus.PENDING && 
               (scheduledSendTime == null || LocalDateTime.now().isAfter(scheduledSendTime)) &&
               !isExpired();
    }

    /**
     * 增加重试次数
     */
    public void incrementRetryCount() {
        this.retryCount++;
    }

    /**
     * 检查是否达到最大重试次数
     */
    public boolean hasReachedMaxRetries() {
        return retryCount >= maxRetryCount;
    }

    /**
     * 获取模板变量Map
     */
    public Map<String, Object> getTemplateVariablesMap() {
        // 实现JSON字符串转Map的逻辑
        return new HashMap<>();
    }

    /**
     * 获取元数据Map
     */
    public Map<String, Object> getMetadataMap() {
        // 实现JSON字符串转Map的逻辑
        return new HashMap<>();
    }

    /**
     * 获取渠道投递结果Map
     */
    public Map<String, Object> getChannelResultsMap() {
        // 实现JSON字符串转Map的逻辑
        return new HashMap<>();
    }

    /**
     * 检查是否包含指定渠道
     */
    public boolean hasChannel(NotificationChannel channel) {
        return channels != null && channels.contains(channel.name());
    }

    /**
     * 获取通知渠道列表
     */
    public List<NotificationChannel> getChannelList() {
        // 实现字符串转枚举列表的逻辑
        return List.of();
    }

    /**
     * 检查是否已采取行动
     */
    public boolean hasActionTaken() {
        return actionTaken != null && actionTaken;
    }

    /**
     * 计算发送延迟（毫秒）
     */
    public long getSendDelay() {
        if (scheduledSendTime != null && actualSendTime != null) {
            return java.time.Duration.between(scheduledSendTime, actualSendTime).toMillis();
        }
        return 0;
    }

    /**
     * 计算阅读延迟（毫秒）
     */
    public long getReadDelay() {
        if (actualSendTime != null && readTime != null) {
            return java.time.Duration.between(actualSendTime, readTime).toMillis();
        }
        return 0;
    }

    /**
     * 计算确认延迟（毫秒）
     */
    public long getAcknowledgeDelay() {
        if (actualSendTime != null && acknowledgedTime != null) {
            return java.time.Duration.between(actualSendTime, acknowledgedTime).toMillis();
        }
        return 0;
    }

    /**
     * 检查通知状态是否为最终状态
     */
    public boolean isFinalStatus() {
        return status == NotificationStatus.DELIVERED || 
               status == NotificationStatus.READ || 
               status == NotificationStatus.FAILED || 
               status == NotificationStatus.CANCELLED || 
               status == NotificationStatus.EXPIRED;
    }

    /**
     * 获取通知摘要
     */
    public String getNotificationSummary() {
        return String.format("[%s] %s - %s (用户: %d, 状态: %s)", 
            priority.name(), notificationType.name(), title, userId, status.name());
    }

    /**
     * 检查是否为风险相关通知
     */
    public boolean isRiskRelated() {
        return notificationType == NotificationType.RISK_ALERT || 
               riskAssessmentId != null || 
               riskMonitoringId != null;
    }

    /**
     * 检查是否为账户相关通知
     */
    public boolean isAccountRelated() {
        return notificationType == NotificationType.ACCOUNT_NOTIFICATION || 
               accountId != null;
    }

    /**
     * 检查是否为系统通知
     */
    public boolean isSystemNotification() {
        return notificationType == NotificationType.SYSTEM_ANNOUNCEMENT || 
               notificationType == NotificationType.MAINTENANCE_NOTICE;
    }
}