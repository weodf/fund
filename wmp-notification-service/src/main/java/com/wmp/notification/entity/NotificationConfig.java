package com.wmp.notification.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.index.Indexed;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Min;
import javax.validation.constraints.Max;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.List;

/**
 * 通知配置实体类
 * 用于管理系统通知的各种配置参数
 *
 * @author WMP Team
 * @version 1.0
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Document(collection = "notification_configs")
public class NotificationConfig {

    /**
     * 配置ID
     */
    @Id
    private String id;

    /**
     * 配置编码（唯一标识）
     */
    @Field("config_code")
    @Indexed(unique = true)
    @NotBlank(message = "配置编码不能为空")
    private String configCode;

    /**
     * 配置名称
     */
    @Field("config_name")
    @NotBlank(message = "配置名称不能为空")
    private String configName;

    /**
     * 配置描述
     */
    @Field("description")
    private String description;

    /**
     * 配置分类
     */
    @Field("category")
    @NotNull(message = "配置分类不能为空")
    private ConfigCategory category;

    /**
     * 配置类型
     */
    @Field("config_type")
    @NotNull(message = "配置类型不能为空")
    private ConfigType configType;

    /**
     * 配置值
     */
    @Field("config_value")
    @NotBlank(message = "配置值不能为空")
    private String configValue;

    /**
     * 默认值
     */
    @Field("default_value")
    private String defaultValue;

    /**
     * 配置选项（用于枚举类型）
     */
    @Field("config_options")
    private List<String> configOptions;

    /**
     * 最小值（用于数值类型）
     */
    @Field("min_value")
    private Double minValue;

    /**
     * 最大值（用于数值类型）
     */
    @Field("max_value")
    private Double maxValue;

    /**
     * 配置单位
     */
    @Field("unit")
    private String unit;

    /**
     * 是否必需
     */
    @Field("required")
    private Boolean required = false;

    /**
     * 是否启用
     */
    @Field("enabled")
    private Boolean enabled = true;

    /**
     * 是否只读
     */
    @Field("readonly")
    private Boolean readonly = false;

    /**
     * 是否敏感信息
     */
    @Field("sensitive")
    private Boolean sensitive = false;

    /**
     * 配置级别
     */
    @Field("config_level")
    @NotNull(message = "配置级别不能为空")
    private ConfigLevel configLevel;

    /**
     * 适用范围
     */
    @Field("scope")
    private ConfigScope scope;

    /**
     * 生效时间
     */
    @Field("effective_time")
    private LocalDateTime effectiveTime;

    /**
     * 失效时间
     */
    @Field("expiry_time")
    private LocalDateTime expiryTime;

    /**
     * 版本号
     */
    @Field("version")
    @Min(value = 1, message = "版本号必须大于0")
    private Integer version = 1;

    /**
     * 排序顺序
     */
    @Field("sort_order")
    private Integer sortOrder = 0;

    /**
     * 验证规则
     */
    @Field("validation_rule")
    private String validationRule;

    /**
     * 验证错误消息
     */
    @Field("validation_message")
    private String validationMessage;

    /**
     * 依赖配置
     */
    @Field("dependencies")
    private List<String> dependencies;

    /**
     * 扩展属性
     */
    @Field("extended_properties")
    private Map<String, Object> extendedProperties;

    /**
     * 标签
     */
    @Field("tags")
    private List<String> tags;

    /**
     * 创建时间
     */
    @Field("created_time")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @Field("updated_time")
    private LocalDateTime updatedTime;

    /**
     * 创建人
     */
    @Field("created_by")
    private String createdBy;

    /**
     * 更新人
     */
    @Field("updated_by")
    private String updatedBy;

    /**
     * 备注
     */
    @Field("remarks")
    private String remarks;

    /**
     * 配置分类枚举
     */
    public enum ConfigCategory {
        SYSTEM("系统配置"),
        NOTIFICATION("通知配置"),
        CHANNEL("渠道配置"),
        TEMPLATE("模板配置"),
        RATE_LIMIT("限流配置"),
        RETRY("重试配置"),
        SECURITY("安全配置"),
        PERFORMANCE("性能配置"),
        MONITORING("监控配置"),
        INTEGRATION("集成配置");

        private final String description;

        ConfigCategory(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 配置类型枚举
     */
    public enum ConfigType {
        STRING("字符串"),
        INTEGER("整数"),
        DOUBLE("浮点数"),
        BOOLEAN("布尔值"),
        ENUM("枚举"),
        JSON("JSON对象"),
        LIST("列表"),
        PASSWORD("密码"),
        URL("URL地址"),
        EMAIL("邮箱地址"),
        PHONE("电话号码"),
        DATE("日期"),
        DATETIME("日期时间"),
        DURATION("时间间隔"),
        FILE_PATH("文件路径"),
        REGEX("正则表达式");

        private final String description;

        ConfigType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 配置级别枚举
     */
    public enum ConfigLevel {
        SYSTEM("系统级", 1),
        APPLICATION("应用级", 2),
        MODULE("模块级", 3),
        USER("用户级", 4),
        SESSION("会话级", 5);

        private final String description;
        private final int priority;

        ConfigLevel(String description, int priority) {
            this.description = description;
            this.priority = priority;
        }

        public String getDescription() {
            return description;
        }

        public int getPriority() {
            return priority;
        }
    }

    /**
     * 配置范围枚举
     */
    public enum ConfigScope {
        GLOBAL("全局"),
        TENANT("租户"),
        USER("用户"),
        ROLE("角色"),
        DEPARTMENT("部门"),
        CHANNEL("渠道"),
        TEMPLATE("模板"),
        NOTIFICATION_TYPE("通知类型");

        private final String description;

        ConfigScope(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    // ==================== 业务方法 ====================

    /**
     * 检查配置是否有效
     *
     * @return 是否有效
     */
    public boolean isValid() {
        if (!enabled) {
            return false;
        }
        
        LocalDateTime now = LocalDateTime.now();
        
        // 检查生效时间
        if (effectiveTime != null && now.isBefore(effectiveTime)) {
            return false;
        }
        
        // 检查失效时间
        if (expiryTime != null && now.isAfter(expiryTime)) {
            return false;
        }
        
        return true;
    }

    /**
     * 检查配置是否已过期
     *
     * @return 是否已过期
     */
    public boolean isExpired() {
        return expiryTime != null && LocalDateTime.now().isAfter(expiryTime);
    }

    /**
     * 检查配置是否已生效
     *
     * @return 是否已生效
     */
    public boolean isEffective() {
        return effectiveTime == null || LocalDateTime.now().isAfter(effectiveTime);
    }

    /**
     * 检查配置是否为必需
     *
     * @return 是否为必需
     */
    public boolean isRequired() {
        return Boolean.TRUE.equals(required);
    }

    /**
     * 检查配置是否启用
     *
     * @return 是否启用
     */
    public boolean isEnabled() {
        return Boolean.TRUE.equals(enabled);
    }

    /**
     * 检查配置是否只读
     *
     * @return 是否只读
     */
    public boolean isReadonly() {
        return Boolean.TRUE.equals(readonly);
    }

    /**
     * 检查配置是否为敏感信息
     *
     * @return 是否为敏感信息
     */
    public boolean isSensitive() {
        return Boolean.TRUE.equals(sensitive);
    }

    /**
     * 获取配置值（根据类型转换）
     *
     * @param targetType 目标类型
     * @param <T>        泛型类型
     * @return 转换后的值
     */
    @SuppressWarnings("unchecked")
    public <T> T getTypedValue(Class<T> targetType) {
        if (configValue == null) {
            return null;
        }
        
        try {
            switch (configType) {
                case STRING:
                    return (T) configValue;
                case INTEGER:
                    return (T) Integer.valueOf(configValue);
                case DOUBLE:
                    return (T) Double.valueOf(configValue);
                case BOOLEAN:
                    return (T) Boolean.valueOf(configValue);
                case JSON:
                    // 这里需要JSON解析库
                    return (T) configValue;
                default:
                    return (T) configValue;
            }
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 验证配置值
     *
     * @return 验证结果
     */
    public boolean validateValue() {
        if (configValue == null || configValue.trim().isEmpty()) {
            return !isRequired();
        }
        
        // 根据类型验证
        switch (configType) {
            case INTEGER:
                try {
                    int intValue = Integer.parseInt(configValue);
                    if (minValue != null && intValue < minValue) {
                        return false;
                    }
                    if (maxValue != null && intValue > maxValue) {
                        return false;
                    }
                } catch (NumberFormatException e) {
                    return false;
                }
                break;
            case DOUBLE:
                try {
                    double doubleValue = Double.parseDouble(configValue);
                    if (minValue != null && doubleValue < minValue) {
                        return false;
                    }
                    if (maxValue != null && doubleValue > maxValue) {
                        return false;
                    }
                } catch (NumberFormatException e) {
                    return false;
                }
                break;
            case BOOLEAN:
                if (!"true".equalsIgnoreCase(configValue) && !"false".equalsIgnoreCase(configValue)) {
                    return false;
                }
                break;
            case ENUM:
                if (configOptions != null && !configOptions.contains(configValue)) {
                    return false;
                }
                break;
            case EMAIL:
                return configValue.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
            case URL:
                return configValue.matches("^https?://.*");
            case PHONE:
                return configValue.matches("^[0-9+\\-\\s()]+$");
        }
        
        // 自定义验证规则
        if (validationRule != null && !validationRule.trim().isEmpty()) {
            try {
                return configValue.matches(validationRule);
            } catch (Exception e) {
                return false;
            }
        }
        
        return true;
    }

    /**
     * 获取扩展属性值
     *
     * @param key 属性键
     * @return 属性值
     */
    public Object getExtendedProperty(String key) {
        return extendedProperties != null ? extendedProperties.get(key) : null;
    }

    /**
     * 设置扩展属性值
     *
     * @param key   属性键
     * @param value 属性值
     */
    public void setExtendedProperty(String key, Object value) {
        if (extendedProperties == null) {
            extendedProperties = new java.util.HashMap<>();
        }
        extendedProperties.put(key, value);
    }

    /**
     * 检查是否包含指定标签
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
            tags = new java.util.ArrayList<>();
        }
        if (!tags.contains(tag)) {
            tags.add(tag);
        }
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
     * 检查是否有依赖配置
     *
     * @return 是否有依赖
     */
    public boolean hasDependencies() {
        return dependencies != null && !dependencies.isEmpty();
    }

    /**
     * 添加依赖配置
     *
     * @param configCode 配置编码
     */
    public void addDependency(String configCode) {
        if (dependencies == null) {
            dependencies = new java.util.ArrayList<>();
        }
        if (!dependencies.contains(configCode)) {
            dependencies.add(configCode);
        }
    }

    /**
     * 移除依赖配置
     *
     * @param configCode 配置编码
     */
    public void removeDependency(String configCode) {
        if (dependencies != null) {
            dependencies.remove(configCode);
        }
    }

    /**
     * 获取配置摘要
     *
     * @return 配置摘要
     */
    public String getConfigSummary() {
        return String.format("%s (%s): %s [%s]", 
                configName, configCode, 
                isSensitive() ? "***" : configValue, 
                configType.getDescription());
    }

    /**
     * 检查配置是否可以编辑
     *
     * @return 是否可以编辑
     */
    public boolean canEdit() {
        return !isReadonly() && isValid();
    }

    /**
     * 检查配置是否可以删除
     *
     * @return 是否可以删除
     */
    public boolean canDelete() {
        return !isRequired() && !isReadonly();
    }

    /**
     * 获取配置的显示值（敏感信息脱敏）
     *
     * @return 显示值
     */
    public String getDisplayValue() {
        if (isSensitive() && configValue != null) {
            return "***";
        }
        return configValue;
    }

    /**
     * 检查配置是否为系统级
     *
     * @return 是否为系统级
     */
    public boolean isSystemLevel() {
        return ConfigLevel.SYSTEM.equals(configLevel);
    }

    /**
     * 检查配置是否为用户级
     *
     * @return 是否为用户级
     */
    public boolean isUserLevel() {
        return ConfigLevel.USER.equals(configLevel);
    }

    /**
     * 获取配置优先级
     *
     * @return 优先级
     */
    public int getPriority() {
        return configLevel != null ? configLevel.getPriority() : 0;
    }
}