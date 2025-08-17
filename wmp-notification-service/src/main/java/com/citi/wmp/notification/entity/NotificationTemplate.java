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
 * 通知模板实体类
 *
 * @author Wealth Management Platform Team
 */
@Entity
@Table(name = "notification_templates", indexes = {
    @Index(name = "idx_template_code", columnList = "template_code", unique = true),
    @Index(name = "idx_type_channel", columnList = "notification_type, channel"),
    @Index(name = "idx_category_status", columnList = "category, status"),
    @Index(name = "idx_language", columnList = "language")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@EqualsAndHashCode(callSuper = true)
public class NotificationTemplate extends BaseEntity {

    /**
     * 模板ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 模板编码（唯一标识）
     */
    @NotBlank
    @Size(max = 100)
    @Column(name = "template_code", nullable = false, unique = true, length = 100)
    private String templateCode;

    /**
     * 模板名称
     */
    @NotBlank
    @Size(max = 200)
    @Column(name = "template_name", nullable = false, length = 200)
    private String templateName;

    /**
     * 模板描述
     */
    @Size(max = 500)
    @Column(name = "description", length = 500)
    private String description;

    /**
     * 通知类型
     */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "notification_type", nullable = false, length = 50)
    private Notification.NotificationType notificationType;

    /**
     * 通知渠道
     */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "channel", nullable = false, length = 20)
    private Notification.NotificationChannel channel;

    /**
     * 语言
     */
    @NotBlank
    @Size(max = 10)
    @Column(name = "language", nullable = false, length = 10)
    private String language = "zh-CN";

    /**
     * 模板分类
     */
    @Size(max = 50)
    @Column(name = "category", length = 50)
    private String category;

    /**
     * 标题模板
     */
    @NotBlank
    @Size(max = 500)
    @Column(name = "title_template", nullable = false, length = 500)
    private String titleTemplate;

    /**
     * 内容模板
     */
    @NotBlank
    @Column(name = "content_template", nullable = false, columnDefinition = "TEXT")
    private String contentTemplate;

    /**
     * 摘要模板
     */
    @Size(max = 1000)
    @Column(name = "summary_template", length = 1000)
    private String summaryTemplate;

    /**
     * 模板变量定义（JSON格式）
     */
    @Column(name = "variables", columnDefinition = "JSON")
    private String variables;

    /**
     * 默认变量值（JSON格式）
     */
    @Column(name = "default_values", columnDefinition = "JSON")
    private String defaultValues;

    /**
     * 模板样式（CSS或其他样式定义）
     */
    @Column(name = "style", columnDefinition = "TEXT")
    private String style;

    /**
     * 模板布局
     */
    @Size(max = 50)
    @Column(name = "layout", length = 50)
    private String layout;

    /**
     * 模板引擎类型
     */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "engine_type", nullable = false, length = 20)
    private TemplateEngine engineType = TemplateEngine.FREEMARKER;

    /**
     * 模板版本
     */
    @NotBlank
    @Size(max = 20)
    @Column(name = "version", nullable = false, length = 20)
    private String version = "1.0.0";

    /**
     * 模板状态
     */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TemplateStatus status = TemplateStatus.DRAFT;

    /**
     * 是否为默认模板
     */
    @Column(name = "is_default", nullable = false)
    private Boolean isDefault = false;

    /**
     * 优先级
     */
    @Min(1)
    @Max(100)
    @Column(name = "priority", nullable = false)
    private Integer priority = 50;

    /**
     * 生效时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "effective_time")
    private LocalDateTime effectiveTime;

    /**
     * 失效时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "expiry_time")
    private LocalDateTime expiryTime;

    /**
     * 使用次数
     */
    @Min(0)
    @Column(name = "usage_count", nullable = false)
    private Long usageCount = 0L;

    /**
     * 最后使用时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "last_used_time")
    private LocalDateTime lastUsedTime;

    /**
     * 创建人ID
     */
    @Column(name = "created_by")
    private Long createdBy;

    /**
     * 审核人ID
     */
    @Column(name = "reviewed_by")
    private Long reviewedBy;

    /**
     * 审核时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "reviewed_time")
    private LocalDateTime reviewedTime;

    /**
     * 审核意见
     */
    @Size(max = 500)
    @Column(name = "review_comments", length = 500)
    private String reviewComments;

    /**
     * 标签（多个标签用逗号分隔）
     */
    @Size(max = 200)
    @Column(name = "tags", length = 200)
    private String tags;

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
     * 更新时间
     */
    @LastModifiedDate
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "last_modified_date")
    private LocalDateTime lastModifiedDate;

    /**
     * 模板引擎类型枚举
     */
    public enum TemplateEngine {
        FREEMARKER,  // FreeMarker模板引擎
        THYMELEAF,   // Thymeleaf模板引擎
        VELOCITY,    // Velocity模板引擎
        MUSTACHE,    // Mustache模板引擎
        SIMPLE       // 简单字符串替换
    }

    /**
     * 模板状态枚举
     */
    public enum TemplateStatus {
        DRAFT,      // 草稿
        PENDING,    // 待审核
        APPROVED,   // 已审核
        ACTIVE,     // 激活
        INACTIVE,   // 停用
        ARCHIVED    // 归档
    }

    // 业务方法

    /**
     * 检查模板是否有效
     */
    public boolean isValid() {
        LocalDateTime now = LocalDateTime.now();
        return status == TemplateStatus.ACTIVE &&
               (effectiveTime == null || now.isAfter(effectiveTime)) &&
               (expiryTime == null || now.isBefore(expiryTime));
    }

    /**
     * 检查模板是否已过期
     */
    public boolean isExpired() {
        return expiryTime != null && LocalDateTime.now().isAfter(expiryTime);
    }

    /**
     * 检查模板是否已生效
     */
    public boolean isEffective() {
        return effectiveTime == null || LocalDateTime.now().isAfter(effectiveTime);
    }

    /**
     * 检查是否需要审核
     */
    public boolean needsReview() {
        return status == TemplateStatus.PENDING;
    }

    /**
     * 检查是否已审核
     */
    public boolean isReviewed() {
        return reviewedTime != null && reviewedBy != null;
    }

    /**
     * 检查是否为激活状态
     */
    public boolean isActive() {
        return status == TemplateStatus.ACTIVE;
    }

    /**
     * 检查是否为默认模板
     */
    public boolean isDefaultTemplate() {
        return isDefault != null && isDefault;
    }

    /**
     * 增加使用次数
     */
    public void incrementUsageCount() {
        this.usageCount++;
        this.lastUsedTime = LocalDateTime.now();
    }

    /**
     * 获取模板变量列表
     */
    public List<String> getVariableList() {
        // 实现JSON字符串转变量列表的逻辑
        return List.of();
    }

    /**
     * 获取默认变量值Map
     */
    public Map<String, Object> getDefaultValuesMap() {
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
     * 检查是否支持指定渠道
     */
    public boolean supportsChannel(Notification.NotificationChannel targetChannel) {
        return this.channel == targetChannel;
    }

    /**
     * 检查是否支持指定通知类型
     */
    public boolean supportsNotificationType(Notification.NotificationType type) {
        return this.notificationType == type;
    }

    /**
     * 检查是否支持指定语言
     */
    public boolean supportsLanguage(String targetLanguage) {
        return this.language.equals(targetLanguage);
    }

    /**
     * 获取模板标识符
     */
    public String getTemplateIdentifier() {
        return String.format("%s_%s_%s_%s", 
            templateCode, notificationType.name(), channel.name(), language);
    }

    /**
     * 检查模板是否可以编辑
     */
    public boolean canEdit() {
        return status == TemplateStatus.DRAFT || status == TemplateStatus.INACTIVE;
    }

    /**
     * 检查模板是否可以删除
     */
    public boolean canDelete() {
        return status == TemplateStatus.DRAFT || 
               status == TemplateStatus.INACTIVE || 
               status == TemplateStatus.ARCHIVED;
    }

    /**
     * 检查模板是否可以激活
     */
    public boolean canActivate() {
        return status == TemplateStatus.APPROVED || status == TemplateStatus.INACTIVE;
    }

    /**
     * 检查模板是否可以停用
     */
    public boolean canDeactivate() {
        return status == TemplateStatus.ACTIVE;
    }

    /**
     * 检查模板是否可以归档
     */
    public boolean canArchive() {
        return status == TemplateStatus.INACTIVE;
    }

    /**
     * 获取模板状态描述
     */
    public String getStatusDescription() {
        switch (status) {
            case DRAFT: return "草稿";
            case PENDING: return "待审核";
            case APPROVED: return "已审核";
            case ACTIVE: return "激活";
            case INACTIVE: return "停用";
            case ARCHIVED: return "归档";
            default: return "未知";
        }
    }

    /**
     * 获取模板引擎描述
     */
    public String getEngineDescription() {
        switch (engineType) {
            case FREEMARKER: return "FreeMarker";
            case THYMELEAF: return "Thymeleaf";
            case VELOCITY: return "Velocity";
            case MUSTACHE: return "Mustache";
            case SIMPLE: return "简单替换";
            default: return "未知";
        }
    }

    /**
     * 计算模板年龄（天数）
     */
    public long getTemplateAge() {
        return java.time.Duration.between(createdDate, LocalDateTime.now()).toDays();
    }

    /**
     * 检查是否为新模板（创建时间小于7天）
     */
    public boolean isNewTemplate() {
        return getTemplateAge() <= 7;
    }

    /**
     * 检查是否为热门模板（使用次数大于100）
     */
    public boolean isPopularTemplate() {
        return usageCount > 100;
    }

    /**
     * 获取模板摘要
     */
    public String getTemplateSummary() {
        return String.format("[%s] %s - %s/%s (状态: %s, 使用: %d次)", 
            templateCode, templateName, notificationType.name(), 
            channel.name(), getStatusDescription(), usageCount);
    }

    /**
     * 检查模板配置是否完整
     */
    public boolean isConfigurationComplete() {
        return templateCode != null && !templateCode.trim().isEmpty() &&
               templateName != null && !templateName.trim().isEmpty() &&
               titleTemplate != null && !titleTemplate.trim().isEmpty() &&
               contentTemplate != null && !contentTemplate.trim().isEmpty() &&
               notificationType != null &&
               channel != null &&
               language != null && !language.trim().isEmpty();
    }
}