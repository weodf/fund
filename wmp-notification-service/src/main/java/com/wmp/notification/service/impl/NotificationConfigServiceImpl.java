package com.wmp.notification.service.impl;

import com.wmp.notification.entity.NotificationConfig;
import com.wmp.notification.entity.NotificationConfig.ConfigCategory;
import com.wmp.notification.entity.NotificationConfig.ConfigType;
import com.wmp.notification.entity.NotificationConfig.ConfigLevel;
import com.wmp.notification.entity.NotificationConfig.ConfigScope;
import com.wmp.notification.repository.NotificationConfigRepository;
import com.wmp.notification.service.NotificationConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 通知配置服务实现类
 * 提供通知配置相关的业务逻辑实现
 *
 * @author WMP Team
 * @version 1.0
 * @since 2024-01-01
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationConfigServiceImpl implements NotificationConfigService {

    private final NotificationConfigRepository configRepository;

    // ==================== 基础CRUD操作 ====================

    @Override
    @Transactional
    public NotificationConfig createConfig(NotificationConfig config) {
        System.out.println("Creating config: {}", config.getConfigCode());
        
        // 验证配置编码唯一性
        if (configRepository.existsByConfigCode(config.getConfigCode())) {
            throw new IllegalArgumentException("配置编码已存在: " + config.getConfigCode());
        }
        
        // 设置创建时间
        config.setCreatedAt(LocalDateTime.now());
        config.setUpdatedAt(LocalDateTime.now());
        
        // 验证配置
        validateConfigInternal(config);
        
        return configRepository.save(config);
    }

    @Override
    @Transactional
    public List<NotificationConfig> createConfigs(List<NotificationConfig> configs) {
        log.debug("Creating {} configs", configs.size());
        
        // 验证配置编码唯一性
        Set<String> configCodes = configs.stream()
                .map(NotificationConfig::getConfigCode)
                .collect(Collectors.toSet());
        
        if (configCodes.size() != configs.size()) {
            throw new IllegalArgumentException("配置编码存在重复");
        }
        
        List<String> existingCodes = configRepository.findExistingConfigCodes(new ArrayList<>(configCodes));
        if (!existingCodes.isEmpty()) {
            throw new IllegalArgumentException("以下配置编码已存在: " + String.join(", ", existingCodes));
        }
        
        // 设置创建时间并验证
        LocalDateTime now = LocalDateTime.now();
        configs.forEach(config -> {
            config.setCreatedAt(now);
            config.setUpdatedAt(now);
            validateConfigInternal(config);
        });
        
        return configRepository.saveAll(configs);
    }

    @Override
    public Optional<NotificationConfig> getConfigById(String id) {
        log.debug("Getting config by id: {}", id);
        return configRepository.findById(id);
    }

    @Override
    public Optional<NotificationConfig> getConfigByCode(String configCode) {
        log.debug("Getting config by code: {}", configCode);
        return configRepository.findByConfigCode(configCode);
    }

    @Override
    public Page<NotificationConfig> getAllConfigs(Pageable pageable) {
        log.debug("Getting all configs with page: {}", pageable);
        return configRepository.findAll(pageable);
    }

    @Override
    @Transactional
    public NotificationConfig updateConfig(NotificationConfig config) {
        log.debug("Updating config: {}", config.getId());
        
        NotificationConfig existingConfig = configRepository.findById(config.getId())
                .orElseThrow(() -> new IllegalArgumentException("配置不存在: " + config.getId()));
        
        // 检查是否只读
        if (existingConfig.isReadOnly()) {
            throw new IllegalStateException("只读配置不能修改: " + config.getConfigCode());
        }
        
        // 更新字段
        existingConfig.setConfigName(config.getConfigName());
        existingConfig.setDescription(config.getDescription());
        existingConfig.setConfigValue(config.getConfigValue());
        existingConfig.setDefaultValue(config.getDefaultValue());
        existingConfig.setOptions(config.getOptions());
        existingConfig.setMinValue(config.getMinValue());
        existingConfig.setMaxValue(config.getMaxValue());
        existingConfig.setUnit(config.getUnit());
        existingConfig.setRequired(config.isRequired());
        existingConfig.setEnabled(config.isEnabled());
        existingConfig.setSensitive(config.isSensitive());
        existingConfig.setConfigLevel(config.getConfigLevel());
        existingConfig.setApplicableScope(config.getApplicableScope());
        existingConfig.setEffectiveTime(config.getEffectiveTime());
        existingConfig.setExpirationTime(config.getExpirationTime());
        existingConfig.setValidationRule(config.getValidationRule());
        existingConfig.setValidationMessage(config.getValidationMessage());
        existingConfig.setDependencies(config.getDependencies());
        existingConfig.setExtendedProperties(config.getExtendedProperties());
        existingConfig.setTags(config.getTags());
        existingConfig.setUpdatedAt(LocalDateTime.now());
        existingConfig.setUpdatedBy(config.getUpdatedBy());
        existingConfig.setRemarks(config.getRemarks());
        
        // 验证配置
        validateConfigInternal(existingConfig);
        
        return configRepository.save(existingConfig);
    }

    @Override
    @Transactional
    public boolean deleteConfig(String id) {
        log.debug("Deleting config: {}", id);
        
        Optional<NotificationConfig> configOpt = configRepository.findById(id);
        if (configOpt.isEmpty()) {
            return false;
        }
        
        NotificationConfig config = configOpt.get();
        
        // 检查是否为必需配置
        if (config.isRequired()) {
            throw new IllegalStateException("必需配置不能删除: " + config.getConfigCode());
        }
        
        // 检查依赖关系
        List<NotificationConfig> dependentConfigs = configRepository.findByDependenciesContaining(config.getConfigCode());
        if (!dependentConfigs.isEmpty()) {
            String dependentCodes = dependentConfigs.stream()
                    .map(NotificationConfig::getConfigCode)
                    .collect(Collectors.joining(", "));
            throw new IllegalStateException("存在依赖此配置的其他配置，不能删除: " + dependentCodes);
        }
        
        configRepository.deleteById(id);
        return true;
    }

    @Override
    @Transactional
    public long deleteConfigs(List<String> ids) {
        log.debug("Deleting {} configs", ids.size());
        
        long deletedCount = 0;
        for (String id : ids) {
            try {
                if (deleteConfig(id)) {
                    deletedCount++;
                }
            } catch (Exception e) {
                System.out.println("Failed to delete config: {}, error: {}", id, e.getMessage());
            }
        }
        
        return deletedCount;
    }

    // ==================== 查询操作 ====================

    @Override
    public Page<NotificationConfig> getConfigsByCategory(ConfigCategory category, Pageable pageable) {
        log.debug("Getting configs by category: {}", category);
        return configRepository.findByCategory(category, pageable);
    }

    @Override
    public Page<NotificationConfig> getEnabledConfigsByCategory(ConfigCategory category, Pageable pageable) {
        log.debug("Getting enabled configs by category: {}", category);
        return configRepository.findByCategoryAndEnabled(category, true, pageable);
    }

    @Override
    public Page<NotificationConfig> getConfigsByType(ConfigType configType, Pageable pageable) {
        log.debug("Getting configs by type: {}", configType);
        return configRepository.findByConfigType(configType, pageable);
    }

    @Override
    public Page<NotificationConfig> getConfigsByLevel(ConfigLevel configLevel, Pageable pageable) {
        log.debug("Getting configs by level: {}", configLevel);
        return configRepository.findByConfigLevel(configLevel, pageable);
    }

    @Override
    public Page<NotificationConfig> getConfigsByScope(ConfigScope scope, Pageable pageable) {
        log.debug("Getting configs by scope: {}", scope);
        return configRepository.findByApplicableScope(scope, pageable);
    }

    @Override
    public Page<NotificationConfig> getEnabledConfigs(Pageable pageable) {
        log.debug("Getting enabled configs");
        return configRepository.findByEnabled(true, pageable);
    }

    @Override
    public Page<NotificationConfig> getRequiredConfigs(Pageable pageable) {
        log.debug("Getting required configs");
        return configRepository.findByRequired(true, pageable);
    }

    @Override
    public Page<NotificationConfig> getSensitiveConfigs(Pageable pageable) {
        log.debug("Getting sensitive configs");
        return configRepository.findBySensitive(true, pageable);
    }

    @Override
    public Page<NotificationConfig> getConfigsByTag(String tag, Pageable pageable) {
        log.debug("Getting configs by tag: {}", tag);
        return configRepository.findByTagsContaining(tag, pageable);
    }

    @Override
    public Page<NotificationConfig> getExpiredConfigs(Pageable pageable) {
        log.debug("Getting expired configs");
        return configRepository.findByExpirationTimeBefore(LocalDateTime.now(), pageable);
    }

    @Override
    public Page<NotificationConfig> getExpiringConfigs(int days, Pageable pageable) {
        log.debug("Getting expiring configs within {} days", days);
        LocalDateTime expirationThreshold = LocalDateTime.now().plusDays(days);
        return configRepository.findByExpirationTimeBetween(LocalDateTime.now(), expirationThreshold, pageable);
    }

    @Override
    public Page<NotificationConfig> searchConfigs(String keyword, Pageable pageable) {
        log.debug("Searching configs with keyword: {}", keyword);
        return configRepository.findByConfigNameContainingOrDescriptionContaining(keyword, keyword, pageable);
    }

    // ==================== 配置值操作 ====================

    @Override
    public String getConfigValue(String configCode) {
        log.debug("Getting config value for: {}", configCode);
        return configRepository.findByConfigCode(configCode)
                .map(config -> {
                    if (!config.isEnabled()) {
                        log.warn("Config is disabled: {}", configCode);
                        return config.getDefaultValue();
                    }
                    
                    if (config.isExpired()) {
                        log.warn("Config is expired: {}", configCode);
                        return config.getDefaultValue();
                    }
                    
                    return StringUtils.hasText(config.getConfigValue()) ? 
                            config.getConfigValue() : config.getDefaultValue();
                })
                .orElse(null);
    }

    @Override
    @Transactional
    public boolean setConfigValue(String configCode, String value) {
        log.debug("Setting config value for: {}", configCode);
        
        Optional<NotificationConfig> configOpt = configRepository.findByConfigCode(configCode);
        if (configOpt.isEmpty()) {
            log.warn("Config not found: {}", configCode);
            return false;
        }
        
        NotificationConfig config = configOpt.get();
        
        // 检查是否只读
        if (config.isReadOnly()) {
            log.warn("Config is read-only: {}", configCode);
            return false;
        }
        
        // 验证配置值
        Map<String, String> validationResult = validateConfigValue(configCode, value);
        if (!validationResult.isEmpty()) {
            log.warn("Config value validation failed: {}, errors: {}", configCode, validationResult);
            return false;
        }
        
        config.setConfigValue(value);
        config.setUpdatedAt(LocalDateTime.now());
        configRepository.save(config);
        
        return true;
    }

    @Override
    @Transactional
    public int setConfigValues(Map<String, String> configValues) {
        log.debug("Setting {} config values", configValues.size());
        
        int successCount = 0;
        for (Map.Entry<String, String> entry : configValues.entrySet()) {
            if (setConfigValue(entry.getKey(), entry.getValue())) {
                successCount++;
            }
        }
        
        return successCount;
    }

    @Override
    @Transactional
    public boolean resetConfigValue(String configCode) {
        log.debug("Resetting config value for: {}", configCode);
        
        Optional<NotificationConfig> configOpt = configRepository.findByConfigCode(configCode);
        if (configOpt.isEmpty()) {
            return false;
        }
        
        NotificationConfig config = configOpt.get();
        
        if (config.isReadOnly()) {
            return false;
        }
        
        config.setConfigValue(config.getDefaultValue());
        config.setUpdatedAt(LocalDateTime.now());
        configRepository.save(config);
        
        return true;
    }

    // ==================== 配置验证 ====================

    @Override
    public Map<String, String> validateConfig(NotificationConfig config) {
        log.debug("Validating config: {}", config.getConfigCode());
        return validateConfigInternal(config);
    }

    @Override
    public Map<String, String> validateConfigValue(String configCode, String value) {
        log.debug("Validating config value for: {}", configCode);
        
        Map<String, String> errors = new HashMap<>();
        
        Optional<NotificationConfig> configOpt = configRepository.findByConfigCode(configCode);
        if (configOpt.isEmpty()) {
            errors.put("configCode", "配置不存在");
            return errors;
        }
        
        NotificationConfig config = configOpt.get();
        
        // 验证必需性
        if (config.isRequired() && !StringUtils.hasText(value)) {
            errors.put("value", "必需配置不能为空");
            return errors;
        }
        
        if (!StringUtils.hasText(value)) {
            return errors; // 非必需配置可以为空
        }
        
        // 根据类型验证
        switch (config.getConfigType()) {
            case INTEGER:
                try {
                    int intValue = Integer.parseInt(value);
                    if (config.getMinValue() != null && intValue < Integer.parseInt(config.getMinValue())) {
                        errors.put("value", "值不能小于 " + config.getMinValue());
                    }
                    if (config.getMaxValue() != null && intValue > Integer.parseInt(config.getMaxValue())) {
                        errors.put("value", "值不能大于 " + config.getMaxValue());
                    }
                } catch (NumberFormatException e) {
                    errors.put("value", "必须是整数");
                }
                break;
                
            case DECIMAL:
                try {
                    double doubleValue = Double.parseDouble(value);
                    if (config.getMinValue() != null && doubleValue < Double.parseDouble(config.getMinValue())) {
                        errors.put("value", "值不能小于 " + config.getMinValue());
                    }
                    if (config.getMaxValue() != null && doubleValue > Double.parseDouble(config.getMaxValue())) {
                        errors.put("value", "值不能大于 " + config.getMaxValue());
                    }
                } catch (NumberFormatException e) {
                    errors.put("value", "必须是数字");
                }
                break;
                
            case BOOLEAN:
                if (!"true".equalsIgnoreCase(value) && !"false".equalsIgnoreCase(value)) {
                    errors.put("value", "必须是 true 或 false");
                }
                break;
                
            case ENUM:
                if (StringUtils.hasText(config.getOptions())) {
                    String[] options = config.getOptions().split(",");
                    boolean validOption = Arrays.stream(options)
                            .anyMatch(option -> option.trim().equals(value));
                    if (!validOption) {
                        errors.put("value", "必须是以下选项之一: " + config.getOptions());
                    }
                }
                break;
                
            case STRING:
                if (config.getMaxValue() != null) {
                    int maxLength = Integer.parseInt(config.getMaxValue());
                    if (value.length() > maxLength) {
                        errors.put("value", "长度不能超过 " + maxLength + " 个字符");
                    }
                }
                break;
        }
        
        // 自定义验证规则
        if (StringUtils.hasText(config.getValidationRule())) {
            if (!value.matches(config.getValidationRule())) {
                String message = StringUtils.hasText(config.getValidationMessage()) ?
                        config.getValidationMessage() : "值不符合验证规则";
                errors.put("value", message);
            }
        }
        
        return errors;
    }

    @Override
    public boolean existsConfigCode(String configCode) {
        log.debug("Checking if config code exists: {}", configCode);
        return configRepository.existsByConfigCode(configCode);
    }

    // ==================== 配置状态管理 ====================

    @Override
    @Transactional
    public boolean enableConfig(String configCode) {
        log.debug("Enabling config: {}", configCode);
        return updateConfigStatus(configCode, true);
    }

    @Override
    @Transactional
    public boolean disableConfig(String configCode) {
        log.debug("Disabling config: {}", configCode);
        return updateConfigStatus(configCode, false);
    }

    @Override
    @Transactional
    public boolean toggleConfigStatus(String configCode) {
        log.debug("Toggling config status: {}", configCode);
        
        Optional<NotificationConfig> configOpt = configRepository.findByConfigCode(configCode);
        if (configOpt.isEmpty()) {
            return false;
        }
        
        NotificationConfig config = configOpt.get();
        boolean newStatus = !config.isEnabled();
        
        return updateConfigStatus(configCode, newStatus) ? newStatus : config.isEnabled();
    }

    // ==================== 配置统计 ====================

    @Override
    public Map<String, Object> getConfigStatistics() {
        log.debug("Getting config statistics");
        
        Map<String, Object> statistics = new HashMap<>();
        
        statistics.put("totalCount", configRepository.count());
        statistics.put("enabledCount", configRepository.countByEnabled(true));
        statistics.put("disabledCount", configRepository.countByEnabled(false));
        statistics.put("requiredCount", configRepository.countByRequired(true));
        statistics.put("sensitiveCount", configRepository.countBySensitive(true));
        statistics.put("readOnlyCount", configRepository.countByReadOnly(true));
        statistics.put("expiredCount", configRepository.countByExpirationTimeBefore(LocalDateTime.now()));
        
        // 按分类统计
        Map<ConfigCategory, Long> categoryStats = new HashMap<>();
        for (ConfigCategory category : ConfigCategory.values()) {
            categoryStats.put(category, configRepository.countByCategory(category));
        }
        statistics.put("categoryStats", categoryStats);
        
        // 按类型统计
        Map<ConfigType, Long> typeStats = new HashMap<>();
        for (ConfigType type : ConfigType.values()) {
            typeStats.put(type, configRepository.countByConfigType(type));
        }
        statistics.put("typeStats", typeStats);
        
        // 按级别统计
        Map<ConfigLevel, Long> levelStats = new HashMap<>();
        for (ConfigLevel level : ConfigLevel.values()) {
            levelStats.put(level, configRepository.countByConfigLevel(level));
        }
        statistics.put("levelStats", levelStats);
        
        return statistics;
    }

    @Override
    public Map<ConfigCategory, Long> getConfigCountByCategory() {
        log.debug("Getting config count by category");
        
        Map<ConfigCategory, Long> statistics = new HashMap<>();
        for (ConfigCategory category : ConfigCategory.values()) {
            statistics.put(category, configRepository.countByCategory(category));
        }
        
        return statistics;
    }

    @Override
    public Map<ConfigType, Long> getConfigCountByType() {
        log.debug("Getting config count by type");
        
        Map<ConfigType, Long> statistics = new HashMap<>();
        for (ConfigType type : ConfigType.values()) {
            statistics.put(type, configRepository.countByConfigType(type));
        }
        
        return statistics;
    }

    // ==================== 配置导入导出 ====================

    @Override
    public Map<String, Object> exportConfigs(ConfigCategory category, String format) {
        log.debug("Exporting configs with category: {}, format: {}", category, format);
        
        List<NotificationConfig> configs;
        if (category != null) {
            configs = configRepository.findByCategory(category);
        } else {
            configs = configRepository.findAll();
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("count", configs.size());
        result.put("format", format);
        result.put("exportTime", LocalDateTime.now());
        
        if ("json".equalsIgnoreCase(format)) {
            result.put("data", configs);
        } else {
            // 其他格式的导出逻辑
            result.put("data", "Unsupported format: " + format);
        }
        
        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> importConfigs(String configData, String format, boolean overwrite) {
        log.debug("Importing configs with format: {}, overwrite: {}", format, overwrite);
        
        Map<String, Object> result = new HashMap<>();
        result.put("format", format);
        result.put("overwrite", overwrite);
        result.put("importTime", LocalDateTime.now());
        
        try {
            // 这里应该根据format解析configData
            // 简化实现，假设是JSON格式
            result.put("success", true);
            result.put("importedCount", 0);
            result.put("skippedCount", 0);
            result.put("errorCount", 0);
        } catch (Exception e) {
            System.out.println("Failed to import configs", e);
            result.put("success", false);
            result.put("error", e.getMessage());
        }
        
        return result;
    }

    // ==================== 配置清理维护 ====================

    @Override
    @Transactional
    public Map<String, Object> cleanupExpiredConfigs() {
        log.debug("Cleaning up expired configs");
        
        List<NotificationConfig> expiredConfigs = configRepository.findByExpirationTimeBefore(LocalDateTime.now());
        
        int deletedCount = 0;
        for (NotificationConfig config : expiredConfigs) {
            if (!config.isRequired()) {
                configRepository.delete(config);
                deletedCount++;
            }
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("totalExpired", expiredConfigs.size());
        result.put("deletedCount", deletedCount);
        result.put("skippedCount", expiredConfigs.size() - deletedCount);
        result.put("cleanupTime", LocalDateTime.now());
        
        return result;
    }

    @Override
    public Map<String, Object> checkConfigHealth() {
        log.debug("Checking config health");
        
        Map<String, Object> health = new HashMap<>();
        
        long totalConfigs = configRepository.count();
        long expiredConfigs = configRepository.countByExpirationTimeBefore(LocalDateTime.now());
        long disabledConfigs = configRepository.countByEnabled(false);
        long requiredConfigs = configRepository.countByRequired(true);
        
        health.put("status", "healthy");
        health.put("totalConfigs", totalConfigs);
        health.put("expiredConfigs", expiredConfigs);
        health.put("disabledConfigs", disabledConfigs);
        health.put("requiredConfigs", requiredConfigs);
        health.put("checkTime", LocalDateTime.now());
        
        // 健康状态评估
        if (expiredConfigs > totalConfigs * 0.1) {
            health.put("status", "warning");
            health.put("message", "过期配置过多");
        }
        
        if (disabledConfigs > totalConfigs * 0.5) {
            health.put("status", "warning");
            health.put("message", "禁用配置过多");
        }
        
        return health;
    }

    @Override
    public List<Map<String, Object>> getConfigAlerts() {
        log.debug("Getting config alerts");
        
        List<Map<String, Object>> alerts = new ArrayList<>();
        
        // 即将过期的配置
        LocalDateTime alertThreshold = LocalDateTime.now().plusDays(7);
        List<NotificationConfig> expiringConfigs = configRepository.findByExpirationTimeBetween(
                LocalDateTime.now(), alertThreshold);
        
        for (NotificationConfig config : expiringConfigs) {
            Map<String, Object> alert = new HashMap<>();
            alert.put("type", "expiring");
            alert.put("level", "warning");
            alert.put("configCode", config.getConfigCode());
            alert.put("configName", config.getConfigName());
            alert.put("expirationTime", config.getExpirationTime());
            alert.put("message", "配置即将过期");
            alerts.add(alert);
        }
        
        // 已过期的必需配置
        List<NotificationConfig> expiredRequiredConfigs = configRepository.findByRequiredAndExpirationTimeBefore(
                true, LocalDateTime.now());
        
        for (NotificationConfig config : expiredRequiredConfigs) {
            Map<String, Object> alert = new HashMap<>();
            alert.put("type", "expired_required");
            alert.put("level", "error");
            alert.put("configCode", config.getConfigCode());
            alert.put("configName", config.getConfigName());
            alert.put("expirationTime", config.getExpirationTime());
            alert.put("message", "必需配置已过期");
            alerts.add(alert);
        }
        
        return alerts;
    }

    // ==================== 高级功能 ====================

    @Override
    public List<String> recommendConfigValues(String configCode) {
        log.debug("Recommending config values for: {}", configCode);
        
        Optional<NotificationConfig> configOpt = configRepository.findByConfigCode(configCode);
        if (configOpt.isEmpty()) {
            return Collections.emptyList();
        }
        
        NotificationConfig config = configOpt.get();
        List<String> recommendations = new ArrayList<>();
        
        // 添加默认值
        if (StringUtils.hasText(config.getDefaultValue())) {
            recommendations.add(config.getDefaultValue());
        }
        
        // 添加选项值
        if (StringUtils.hasText(config.getOptions())) {
            String[] options = config.getOptions().split(",");
            for (String option : options) {
                if (!recommendations.contains(option.trim())) {
                    recommendations.add(option.trim());
                }
            }
        }
        
        // 根据类型添加推荐值
        switch (config.getConfigType()) {
            case BOOLEAN:
                if (!recommendations.contains("true")) recommendations.add("true");
                if (!recommendations.contains("false")) recommendations.add("false");
                break;
            case INTEGER:
                if (config.getMinValue() != null && config.getMaxValue() != null) {
                    try {
                        int min = Integer.parseInt(config.getMinValue());
                        int max = Integer.parseInt(config.getMaxValue());
                        int mid = (min + max) / 2;
                        recommendations.add(String.valueOf(mid));
                    } catch (NumberFormatException ignored) {
                    }
                }
                break;
        }
        
        return recommendations;
    }

    @Override
    public List<Map<String, Object>> getConfigOptimizationSuggestions() {
        log.debug("Getting config optimization suggestions");
        
        List<Map<String, Object>> suggestions = new ArrayList<>();
        
        // 建议清理过期配置
        long expiredCount = configRepository.countByExpirationTimeBefore(LocalDateTime.now());
        if (expiredCount > 0) {
            Map<String, Object> suggestion = new HashMap<>();
            suggestion.put("type", "cleanup");
            suggestion.put("priority", "medium");
            suggestion.put("title", "清理过期配置");
            suggestion.put("description", "发现 " + expiredCount + " 个过期配置，建议清理");
            suggestion.put("action", "cleanup_expired");
            suggestions.add(suggestion);
        }
        
        // 建议启用禁用的必需配置
        long disabledRequiredCount = configRepository.countByRequiredAndEnabled(true, false);
        if (disabledRequiredCount > 0) {
            Map<String, Object> suggestion = new HashMap<>();
            suggestion.put("type", "enable");
            suggestion.put("priority", "high");
            suggestion.put("title", "启用必需配置");
            suggestion.put("description", "发现 " + disabledRequiredCount + " 个禁用的必需配置，建议启用");
            suggestion.put("action", "enable_required");
            suggestions.add(suggestion);
        }
        
        return suggestions;
    }

    // ==================== 私有辅助方法 ====================

    private Map<String, String> validateConfigInternal(NotificationConfig config) {
        Map<String, String> errors = new HashMap<>();
        
        // 验证必需字段
        if (!StringUtils.hasText(config.getConfigCode())) {
            errors.put("configCode", "配置编码不能为空");
        }
        
        if (!StringUtils.hasText(config.getConfigName())) {
            errors.put("configName", "配置名称不能为空");
        }
        
        if (config.getCategory() == null) {
            errors.put("category", "配置分类不能为空");
        }
        
        if (config.getConfigType() == null) {
            errors.put("configType", "配置类型不能为空");
        }
        
        // 验证配置值
        if (StringUtils.hasText(config.getConfigValue())) {
            Map<String, String> valueErrors = validateConfigValue(config.getConfigCode(), config.getConfigValue());
            errors.putAll(valueErrors);
        }
        
        // 验证时间范围
        if (config.getEffectiveTime() != null && config.getExpirationTime() != null) {
            if (config.getEffectiveTime().isAfter(config.getExpirationTime())) {
                errors.put("effectiveTime", "生效时间不能晚于失效时间");
            }
        }
        
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException("配置验证失败: " + errors);
        }
        
        return errors;
    }

    private boolean updateConfigStatus(String configCode, boolean enabled) {
        Optional<NotificationConfig> configOpt = configRepository.findByConfigCode(configCode);
        if (configOpt.isEmpty()) {
            return false;
        }
        
        NotificationConfig config = configOpt.get();
        config.setEnabled(enabled);
        config.setUpdatedAt(LocalDateTime.now());
        configRepository.save(config);
        
        return true;
    }
}