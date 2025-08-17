package com.wmp.notification.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Min;
import javax.validation.constraints.Max;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;
import java.util.HashMap;
import java.util.HashSet;

/**
 * 通知渠道实体类
 * 定义通知发送渠道的基本信息和配置
 *
 * @author WMP Team
 * @version 1.0
 * @since 2024-01-01
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
@Document(collection = "notification_channels")
public class NotificationChannel {

    /**
     * 渠道ID
     */
    @Id
    private String id;

    /**
     * 渠道编码（唯一标识）
     */
    @NotBlank(message = "渠道编码不能为空")
    @Indexed(unique = true)
    private String channelCode;

    /**
     * 渠道名称
     */
    @NotBlank(message = "渠道名称不能为空")
    private String channelName;

    /**
     * 渠道描述
     */
    private String description;

    /**
     * 渠道类型
     */
    @NotNull(message = "渠道类型不能为空")
    private ChannelType channelType;

    /**
     * 渠道分类
     */
    @NotNull(message = "渠道分类不能为空")
    private ChannelCategory category;

    /**
     * 渠道状态
     */
    @NotNull(message = "渠道状态不能为空")
    @Builder.Default
    private ChannelStatus status = ChannelStatus.ACTIVE;

    /**
     * 是否启用
     */
    @Builder.Default
    private boolean enabled = true;

    /**
     * 优先级（1-10，数字越大优先级越高）
     */
    @Min(value = 1, message = "优先级不能小于1")
    @Max(value = 10, message = "优先级不能大于10")
    @Builder.Default
    private int priority = 5;

    /**
     * 权重（用于负载均衡）
     */
    @Min(value = 0, message = "权重不能小于0")
    @Max(value = 100, message = "权重不能大于100")
    @Builder.Default
    private int weight = 50;

    /**
     * 渠道配置参数
     */
    @Builder.Default
    private Map<String, Object> configuration = new HashMap<>();

    /**
     * 连接配置
     */
    @Builder.Default
    private Map<String, Object> connectionConfig = new HashMap<>();

    /**
     * 认证配置
     */
    @Builder.Default
    private Map<String, Object> authConfig = new HashMap<>();

    /**
     * 限流配置
     */
    private RateLimitConfig rateLimitConfig;

    /**
     * 重试配置
     */
    private RetryConfig retryConfig;

    /**
     * 超时配置（毫秒）
     */
    @Builder.Default
    private long timeoutMs = 30000;

    /**
     * 支持的通知类型
     */
    @Builder.Default
    private Set<String> supportedTypes = new HashSet<>();

    /**
     * 支持的内容格式
     */
    @Builder.Default
    private Set<String> supportedFormats = new HashSet<>();

    /**
     * 最大消息大小（字节）
     */
    @Builder.Default
    private long maxMessageSize = 1048576; // 1MB

    /**
     * 是否支持批量发送
     */
    @Builder.Default
    private boolean supportsBatch = false;

    /**
     * 批量发送最大数量
     */
    @Builder.Default
    private int maxBatchSize = 100;

    /**
     * 是否支持模板
     */
    @Builder.Default
    private boolean supportsTemplate = true;

    /**
     * 是否支持附件
     */
    @Builder.Default
    private boolean supportsAttachment = false;

    /**
     * 是否支持富文本
     */
    @Builder.Default
    private boolean supportsRichText = false;

    /**
     * 是否支持回执
     */
    @Builder.Default
    private boolean supportsReceipt = false;

    /**
     * 健康检查URL
     */
    private String healthCheckUrl;

    /**
     * 健康检查间隔（秒）
     */
    @Builder.Default
    private int healthCheckInterval = 300;

    /**
     * 最后健康检查时间
     */
    private LocalDateTime lastHealthCheck;

    /**
     * 健康状态
     */
    @Builder.Default
    private HealthStatus healthStatus = HealthStatus.UNKNOWN;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 统计信息
     */
    private ChannelStatistics statistics;

    /**
     * 扩展属性
     */
    @Builder.Default
    private Map<String, Object> extendedProperties = new HashMap<>();

    /**
     * 标签
     */
    @Builder.Default
    private Set<String> tags = new HashSet<>();

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 更新人
     */
    private String updatedBy;

    /**
     * 版本号
     */
    @Builder.Default
    private int version = 1;

    /**
     * 备注
     */
    private String remarks;

    // ==================== 枚举定义 ====================

    /**
     * 渠道类型枚举
     */
    public enum ChannelType {
        EMAIL("邮件"),
        SMS("短信"),
        PUSH("推送"),
        WEBHOOK("Webhook"),
        WECHAT("微信"),
        DINGTALK("钉钉"),
        SLACK("Slack"),
        TELEGRAM("Telegram"),
        VOICE("语音"),
        FAX("传真"),
        CUSTOM("自定义");

        private final String description;

        ChannelType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 渠道分类枚举
     */
    public enum ChannelCategory {
        INTERNAL("内部渠道"),
        EXTERNAL("外部渠道"),
        THIRD_PARTY("第三方渠道"),
        SYSTEM("系统渠道");

        private final String description;

        ChannelCategory(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 渠道状态枚举
     */
    public enum ChannelStatus {
        ACTIVE("活跃"),
        INACTIVE("非活跃"),
        MAINTENANCE("维护中"),
        DEPRECATED("已废弃"),
        TESTING("测试中");

        private final String description;

        ChannelStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 健康状态枚举
     */
    public enum HealthStatus {
        HEALTHY("健康"),
        UNHEALTHY("不健康"),
        DEGRADED("降级"),
        UNKNOWN("未知");

        private final String description;

        HealthStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    // ==================== 内部类定义 ====================

    /**
     * 限流配置
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RateLimitConfig {
        /**
         * 是否启用限流
         */
        @Builder.Default
        private boolean enabled = false;

        /**
         * 每秒最大请求数
         */
        @Builder.Default
        private int maxRequestsPerSecond = 10;

        /**
         * 每分钟最大请求数
         */
        @Builder.Default
        private int maxRequestsPerMinute = 600;

        /**
         * 每小时最大请求数
         */
        @Builder.Default
        private int maxRequestsPerHour = 36000;

        /**
         * 每天最大请求数
         */
        @Builder.Default
        private int maxRequestsPerDay = 864000;

        /**
         * 限流策略
         */
        @Builder.Default
        private String strategy = "TOKEN_BUCKET";

        /**
         * 限流窗口大小（秒）
         */
        @Builder.Default
        private int windowSize = 60;
    }

    /**
     * 重试配置
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RetryConfig {
        /**
         * 是否启用重试
         */
        @Builder.Default
        private boolean enabled = true;

        /**
         * 最大重试次数
         */
        @Builder.Default
        private int maxRetries = 3;

        /**
         * 重试间隔（毫秒）
         */
        @Builder.Default
        private long retryInterval = 1000;

        /**
         * 重试间隔倍数
         */
        @Builder.Default
        private double retryMultiplier = 2.0;

        /**
         * 最大重试间隔（毫秒）
         */
        @Builder.Default
        private long maxRetryInterval = 30000;

        /**
         * 重试策略
         */
        @Builder.Default
        private String strategy = "EXPONENTIAL_BACKOFF";

        /**
         * 可重试的错误码
         */
        @Builder.Default
        private Set<String> retryableErrors = new HashSet<>();
    }

    /**
     * 渠道统计信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ChannelStatistics {
        /**
         * 总发送数量
         */
        @Builder.Default
        private long totalSent = 0;

        /**
         * 成功发送数量
         */
        @Builder.Default
        private long successCount = 0;

        /**
         * 失败发送数量
         */
        @Builder.Default
        private long failureCount = 0;

        /**
         * 平均响应时间（毫秒）
         */
        @Builder.Default
        private double avgResponseTime = 0.0;

        /**
         * 最大响应时间（毫秒）
         */
        @Builder.Default
        private long maxResponseTime = 0;

        /**
         * 最小响应时间（毫秒）
         */
        @Builder.Default
        private long minResponseTime = Long.MAX_VALUE;

        /**
         * 最后发送时间
         */
        private LocalDateTime lastSentTime;

        /**
         * 最后成功时间
         */
        private LocalDateTime lastSuccessTime;

        /**
         * 最后失败时间
         */
        private LocalDateTime lastFailureTime;

        /**
         * 统计更新时间
         */
        private LocalDateTime updatedAt;
    }

    // ==================== 业务方法 ====================

    /**
     * 检查渠道是否可用
     *
     * @return 是否可用
     */
    public boolean isAvailable() {
        return enabled && status == ChannelStatus.ACTIVE && 
               (healthStatus == HealthStatus.HEALTHY || healthStatus == HealthStatus.DEGRADED);
    }

    /**
     * 检查是否支持指定的通知类型
     *
     * @param notificationType 通知类型
     * @return 是否支持
     */
    public boolean supportsNotificationType(String notificationType) {
        return supportedTypes.isEmpty() || supportedTypes.contains(notificationType);
    }

    /**
     * 检查是否支持指定的内容格式
     *
     * @param format 内容格式
     * @return 是否支持
     */
    public boolean supportsFormat(String format) {
        return supportedFormats.isEmpty() || supportedFormats.contains(format);
    }

    /**
     * 检查消息大小是否超限
     *
     * @param messageSize 消息大小
     * @return 是否超限
     */
    public boolean isMessageSizeExceeded(long messageSize) {
        return messageSize > maxMessageSize;
    }

    /**
     * 检查批量大小是否超限
     *
     * @param batchSize 批量大小
     * @return 是否超限
     */
    public boolean isBatchSizeExceeded(int batchSize) {
        return !supportsBatch || batchSize > maxBatchSize;
    }

    /**
     * 获取成功率
     *
     * @return 成功率（0-1）
     */
    public double getSuccessRate() {
        if (statistics == null || statistics.getTotalSent() == 0) {
            return 0.0;
        }
        return (double) statistics.getSuccessCount() / statistics.getTotalSent();
    }

    /**
     * 获取失败率
     *
     * @return 失败率（0-1）
     */
    public double getFailureRate() {
        return 1.0 - getSuccessRate();
    }

    /**
     * 检查是否需要健康检查
     *
     * @return 是否需要健康检查
     */
    public boolean needsHealthCheck() {
        if (lastHealthCheck == null) {
            return true;
        }
        return lastHealthCheck.plusSeconds(healthCheckInterval).isBefore(LocalDateTime.now());
    }

    /**
     * 更新健康状态
     *
     * @param status 健康状态
     * @param errorMessage 错误信息
     */
    public void updateHealthStatus(HealthStatus status, String errorMessage) {
        this.healthStatus = status;
        this.errorMessage = errorMessage;
        this.lastHealthCheck = LocalDateTime.now();
    }

    /**
     * 获取配置值
     *
     * @param key 配置键
     * @return 配置值
     */
    public Object getConfigValue(String key) {
        return configuration.get(key);
    }

    /**
     * 设置配置值
     *
     * @param key 配置键
     * @param value 配置值
     */
    public void setConfigValue(String key, Object value) {
        if (configuration == null) {
            configuration = new HashMap<>();
        }
        configuration.put(key, value);
    }

    /**
     * 获取扩展属性
     *
     * @param key 属性键
     * @return 属性值
     */
    public Object getExtendedProperty(String key) {
        return extendedProperties.get(key);
    }

    /**
     * 设置扩展属性
     *
     * @param key 属性键
     * @param value 属性值
     */
    public void setExtendedProperty(String key, Object value) {
        if (extendedProperties == null) {
            extendedProperties = new HashMap<>();
        }
        extendedProperties.put(key, value);
    }

    /**
     * 检查是否包含标签
     *
     * @param tag 标签
     * @return 是否包含
     */
    public boolean hasTag(String tag) {
        return tags != null && tags.contains(tag);
    }

    /**
     * 添加标签
     *
     * @param tag 标签
     */
    public void addTag(String tag) {
        if (tags == null) {
            tags = new HashSet<>();
        }
        tags.add(tag);
    }

    /**
     * 移除标签
     *
     * @param tag 标签
     */
    public void removeTag(String tag) {
        if (tags != null) {
            tags.remove(tag);
        }
    }

    /**
     * 获取渠道摘要信息
     *
     * @return 摘要信息
     */
    public String getSummary() {
        return String.format("%s(%s) - %s - %s", 
                channelName, channelCode, channelType.getDescription(), status.getDescription());
    }

    /**
     * 检查渠道是否健康
     *
     * @return 是否健康
     */
    public boolean isHealthy() {
        return healthStatus == HealthStatus.HEALTHY;
    }

    /**
     * 检查渠道是否降级
     *
     * @return 是否降级
     */
    public boolean isDegraded() {
        return healthStatus == HealthStatus.DEGRADED;
    }

    /**
     * 检查渠道是否不健康
     *
     * @return 是否不健康
     */
    public boolean isUnhealthy() {
        return healthStatus == HealthStatus.UNHEALTHY;
    }

    /**
     * 获取渠道权重（考虑健康状态）
     *
     * @return 实际权重
     */
    public int getEffectiveWeight() {
        if (!isAvailable()) {
            return 0;
        }
        
        switch (healthStatus) {
            case HEALTHY:
                return weight;
            case DEGRADED:
                return weight / 2;
            case UNHEALTHY:
            case UNKNOWN:
            default:
                return 0;
        }
    }

    /**
     * 获取渠道优先级（考虑健康状态）
     *
     * @return 实际优先级
     */
    public int getEffectivePriority() {
        if (!isAvailable()) {
            return 0;
        }
        
        switch (healthStatus) {
            case HEALTHY:
                return priority;
            case DEGRADED:
                return Math.max(1, priority - 2);
            case UNHEALTHY:
            case UNKNOWN:
            default:
                return 0;
        }
    }
}