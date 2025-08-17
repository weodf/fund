package com.citi.wmp.notification.entity;

import com.citi.wmp.common.entity.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 通知日志实体类
 *
 * @author Wealth Management Platform Team
 */
@Entity
@Table(name = "notification_logs", indexes = {
    @Index(name = "idx_notification_id", columnList = "notification_id"),
    @Index(name = "idx_user_id", columnList = "user_id"),
    @Index(name = "idx_channel_status", columnList = "channel, status"),
    @Index(name = "idx_created_date", columnList = "created_date"),
    @Index(name = "idx_operation_type", columnList = "operation_type")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@EqualsAndHashCode(callSuper = true)
public class NotificationLog extends BaseEntity {

    /**
     * 日志ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 通知ID
     */
    @NotNull
    @Column(name = "notification_id", nullable = false)
    private Long notificationId;

    /**
     * 用户ID
     */
    @NotNull
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 操作类型
     */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "operation_type", nullable = false, length = 30)
    private OperationType operationType;

    /**
     * 通知渠道
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "channel", length = 20)
    private Notification.NotificationChannel channel;

    /**
     * 操作状态
     */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private OperationStatus status;

    /**
     * 操作描述
     */
    @Size(max = 500)
    @Column(name = "description", length = 500)
    private String description;

    /**
     * 操作前状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "before_status", length = 20)
    private Notification.NotificationStatus beforeStatus;

    /**
     * 操作后状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "after_status", length = 20)
    private Notification.NotificationStatus afterStatus;

    /**
     * 请求数据（JSON格式）
     */
    @Column(name = "request_data", columnDefinition = "JSON")
    private String requestData;

    /**
     * 响应数据（JSON格式）
     */
    @Column(name = "response_data", columnDefinition = "JSON")
    private String responseData;

    /**
     * 错误信息
     */
    @Size(max = 1000)
    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    /**
     * 错误代码
     */
    @Size(max = 50)
    @Column(name = "error_code", length = 50)
    private String errorCode;

    /**
     * 处理时长（毫秒）
     */
    @Min(0)
    @Column(name = "processing_time_ms")
    private Long processingTimeMs;

    /**
     * 重试次数
     */
    @Min(0)
    @Column(name = "retry_count", nullable = false)
    private Integer retryCount = 0;

    /**
     * 外部系统响应码
     */
    @Size(max = 20)
    @Column(name = "external_response_code", length = 20)
    private String externalResponseCode;

    /**
     * 外部系统消息ID
     */
    @Size(max = 100)
    @Column(name = "external_message_id", length = 100)
    private String externalMessageId;

    /**
     * 投递回执
     */
    @Column(name = "delivery_receipt", columnDefinition = "TEXT")
    private String deliveryReceipt;

    /**
     * 客户端IP地址
     */
    @Size(max = 45)
    @Column(name = "client_ip", length = 45)
    private String clientIp;

    /**
     * 用户代理
     */
    @Size(max = 500)
    @Column(name = "user_agent", length = 500)
    private String userAgent;

    /**
     * 设备信息
     */
    @Size(max = 200)
    @Column(name = "device_info", length = 200)
    private String deviceInfo;

    /**
     * 地理位置信息
     */
    @Size(max = 200)
    @Column(name = "location_info", length = 200)
    private String locationInfo;

    /**
     * 操作员ID
     */
    @Column(name = "operator_id")
    private Long operatorId;

    /**
     * 操作来源
     */
    @Size(max = 50)
    @Column(name = "operation_source", length = 50)
    private String operationSource;

    /**
     * 会话ID
     */
    @Size(max = 100)
    @Column(name = "session_id", length = 100)
    private String sessionId;

    /**
     * 跟踪ID
     */
    @Size(max = 100)
    @Column(name = "trace_id", length = 100)
    private String traceId;

    /**
     * 扩展属性（JSON格式）
     */
    @Column(name = "extra_properties", columnDefinition = "JSON")
    private String extraProperties;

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
     * 操作类型枚举
     */
    public enum OperationType {
        CREATE,           // 创建通知
        SEND,             // 发送通知
        DELIVER,          // 投递通知
        READ,             // 阅读通知
        ACKNOWLEDGE,      // 确认通知
        RETRY,            // 重试发送
        CANCEL,           // 取消通知
        EXPIRE,           // 通知过期
        UPDATE,           // 更新通知
        DELETE,           // 删除通知
        BATCH_SEND,       // 批量发送
        TEMPLATE_RENDER,  // 模板渲染
        CHANNEL_SWITCH,   // 渠道切换
        PRIORITY_CHANGE,  // 优先级变更
        STATUS_CHANGE     // 状态变更
    }

    /**
     * 操作状态枚举
     */
    public enum OperationStatus {
        SUCCESS,    // 成功
        FAILED,     // 失败
        PENDING,    // 处理中
        TIMEOUT,    // 超时
        CANCELLED,  // 已取消
        PARTIAL     // 部分成功
    }

    // 业务方法

    /**
     * 检查操作是否成功
     */
    public boolean isSuccess() {
        return status == OperationStatus.SUCCESS;
    }

    /**
     * 检查操作是否失败
     */
    public boolean isFailed() {
        return status == OperationStatus.FAILED;
    }

    /**
     * 检查是否为发送操作
     */
    public boolean isSendOperation() {
        return operationType == OperationType.SEND || 
               operationType == OperationType.DELIVER ||
               operationType == OperationType.BATCH_SEND;
    }

    /**
     * 检查是否为用户交互操作
     */
    public boolean isUserInteraction() {
        return operationType == OperationType.READ || 
               operationType == OperationType.ACKNOWLEDGE;
    }

    /**
     * 检查是否为系统操作
     */
    public boolean isSystemOperation() {
        return operationType == OperationType.EXPIRE || 
               operationType == OperationType.RETRY ||
               operationType == OperationType.TEMPLATE_RENDER;
    }

    /**
     * 检查是否有错误信息
     */
    public boolean hasError() {
        return errorMessage != null && !errorMessage.trim().isEmpty();
    }

    /**
     * 检查是否为重试操作
     */
    public boolean isRetryOperation() {
        return operationType == OperationType.RETRY || retryCount > 0;
    }

    /**
     * 检查是否为状态变更操作
     */
    public boolean isStatusChangeOperation() {
        return beforeStatus != null && afterStatus != null && beforeStatus != afterStatus;
    }

    /**
     * 获取请求数据Map
     */
    public Map<String, Object> getRequestDataMap() {
        // 实现JSON字符串转Map的逻辑
        return new HashMap<>();
    }

    /**
     * 获取响应数据Map
     */
    public Map<String, Object> getResponseDataMap() {
        // 实现JSON字符串转Map的逻辑
        return new HashMap<>();
    }

    /**
     * 获取扩展属性Map
     */
    public Map<String, Object> getExtraPropertiesMap() {
        // 实现JSON字符串转Map的逻辑
        return new HashMap<>();
    }

    /**
     * 检查处理时间是否超过阈值
     */
    public boolean isProcessingTimeSlow(long thresholdMs) {
        return processingTimeMs != null && processingTimeMs > thresholdMs;
    }

    /**
     * 获取操作类型描述
     */
    public String getOperationTypeDescription() {
        switch (operationType) {
            case CREATE: return "创建通知";
            case SEND: return "发送通知";
            case DELIVER: return "投递通知";
            case READ: return "阅读通知";
            case ACKNOWLEDGE: return "确认通知";
            case RETRY: return "重试发送";
            case CANCEL: return "取消通知";
            case EXPIRE: return "通知过期";
            case UPDATE: return "更新通知";
            case DELETE: return "删除通知";
            case BATCH_SEND: return "批量发送";
            case TEMPLATE_RENDER: return "模板渲染";
            case CHANNEL_SWITCH: return "渠道切换";
            case PRIORITY_CHANGE: return "优先级变更";
            case STATUS_CHANGE: return "状态变更";
            default: return "未知操作";
        }
    }

    /**
     * 获取操作状态描述
     */
    public String getOperationStatusDescription() {
        switch (status) {
            case SUCCESS: return "成功";
            case FAILED: return "失败";
            case PENDING: return "处理中";
            case TIMEOUT: return "超时";
            case CANCELLED: return "已取消";
            case PARTIAL: return "部分成功";
            default: return "未知状态";
        }
    }

    /**
     * 获取状态变更描述
     */
    public String getStatusChangeDescription() {
        if (beforeStatus != null && afterStatus != null) {
            return String.format("%s -> %s", beforeStatus.name(), afterStatus.name());
        }
        return "无状态变更";
    }

    /**
     * 检查是否有外部系统响应
     */
    public boolean hasExternalResponse() {
        return externalResponseCode != null || externalMessageId != null;
    }

    /**
     * 检查是否有投递回执
     */
    public boolean hasDeliveryReceipt() {
        return deliveryReceipt != null && !deliveryReceipt.trim().isEmpty();
    }

    /**
     * 获取处理时间（秒）
     */
    public double getProcessingTimeSeconds() {
        return processingTimeMs != null ? processingTimeMs / 1000.0 : 0.0;
    }

    /**
     * 检查是否为批量操作
     */
    public boolean isBatchOperation() {
        return operationType == OperationType.BATCH_SEND;
    }

    /**
     * 检查是否为模板相关操作
     */
    public boolean isTemplateOperation() {
        return operationType == OperationType.TEMPLATE_RENDER;
    }

    /**
     * 获取日志摘要
     */
    public String getLogSummary() {
        return String.format("[%s] %s - %s (通知: %d, 用户: %d, 渠道: %s)", 
            getOperationTypeDescription(), getOperationStatusDescription(), 
            description != null ? description : "无描述", 
            notificationId, userId, 
            channel != null ? channel.name() : "无渠道");
    }

    /**
     * 检查是否为关键操作
     */
    public boolean isCriticalOperation() {
        return operationType == OperationType.SEND || 
               operationType == OperationType.DELIVER ||
               operationType == OperationType.CANCEL ||
               operationType == OperationType.EXPIRE;
    }

    /**
     * 检查是否需要告警
     */
    public boolean needsAlert() {
        return isFailed() && isCriticalOperation();
    }

    /**
     * 获取日志级别
     */
    public String getLogLevel() {
        if (isFailed()) {
            return isCriticalOperation() ? "ERROR" : "WARN";
        } else if (status == OperationStatus.PARTIAL) {
            return "WARN";
        } else {
            return "INFO";
        }
    }
}