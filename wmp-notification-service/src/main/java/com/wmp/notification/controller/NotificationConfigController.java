package com.wmp.notification.controller;

import com.wmp.notification.entity.NotificationConfig;
import com.wmp.notification.entity.NotificationConfig.ConfigCategory;
import com.wmp.notification.entity.NotificationConfig.ConfigType;
import com.wmp.notification.entity.NotificationConfig.ConfigLevel;
import com.wmp.notification.entity.NotificationConfig.ConfigScope;
import com.wmp.notification.service.NotificationConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 通知配置控制器
 * 提供通知配置相关的REST API接口
 *
 * @author WMP Team
 * @version 1.0
 * @since 2024-01-01
 */
@RestController
@RequestMapping("/api/v1/notification-configs")
@RequiredArgsConstructor
@Validated
@Tag(name = "通知配置管理", description = "通知配置相关的API接口")
public class NotificationConfigController {

    private final NotificationConfigService notificationConfigService;

    // ==================== 基础CRUD操作 ====================

    /**
     * 创建配置
     *
     * @param config 配置信息
     * @return 创建的配置
     */
    @PostMapping
    @Operation(summary = "创建配置", description = "创建新的通知配置")
    public ResponseEntity<NotificationConfig> createConfig(
            @Valid @RequestBody NotificationConfig config) {
        System.out.println("Creating config: " + config.getConfigCode());
        NotificationConfig createdConfig = notificationConfigService.createConfig(config);
        return ResponseEntity.ok(createdConfig);
    }

    /**
     * 批量创建配置
     *
     * @param configs 配置列表
     * @return 创建的配置列表
     */
    @PostMapping("/batch")
    @Operation(summary = "批量创建配置", description = "批量创建多个通知配置")
    public ResponseEntity<List<NotificationConfig>> createConfigs(
            @Valid @RequestBody @NotEmpty List<NotificationConfig> configs) {
        System.out.println("Creating " + configs.size() + " configs");
        List<NotificationConfig> createdConfigs = notificationConfigService.createConfigs(configs);
        return ResponseEntity.ok(createdConfigs);
    }

    /**
     * 根据ID查询配置
     *
     * @param id 配置ID
     * @return 配置信息
     */
    @GetMapping("/{id}")
    @Operation(summary = "查询配置详情", description = "根据ID查询配置详细信息")
    public ResponseEntity<NotificationConfig> getConfigById(
            @PathVariable @NotBlank String id) {
        log.debug("Getting config by id: {}", id);
        return notificationConfigService.getConfigById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 根据配置编码查询配置
     *
     * @param configCode 配置编码
     * @return 配置信息
     */
    @GetMapping("/code/{configCode}")
    @Operation(summary = "按编码查询配置", description = "根据配置编码查询配置信息")
    public ResponseEntity<NotificationConfig> getConfigByCode(
            @PathVariable @NotBlank String configCode) {
        log.debug("Getting config by code: {}", configCode);
        return notificationConfigService.getConfigByCode(configCode)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 查询所有配置
     *
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    @GetMapping
    @Operation(summary = "查询所有配置", description = "分页查询所有配置")
    public ResponseEntity<Page<NotificationConfig>> getAllConfigs(
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting all configs with page: {}", pageable);
        Page<NotificationConfig> configs = notificationConfigService.getAllConfigs(pageable);
        return ResponseEntity.ok(configs);
    }

    /**
     * 更新配置
     *
     * @param id     配置ID
     * @param config 配置信息
     * @return 更新的配置
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新配置", description = "更新指定的配置信息")
    public ResponseEntity<NotificationConfig> updateConfig(
            @PathVariable @NotBlank String id,
            @Valid @RequestBody NotificationConfig config) {
        log.debug("Updating config: {}", id);
        config.setId(id);
        NotificationConfig updatedConfig = notificationConfigService.updateConfig(config);
        return ResponseEntity.ok(updatedConfig);
    }

    /**
     * 删除配置
     *
     * @param id 配置ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除配置", description = "删除指定的配置")
    public ResponseEntity<Map<String, Object>> deleteConfig(
            @PathVariable @NotBlank String id) {
        log.debug("Deleting config: {}", id);
        boolean deleted = notificationConfigService.deleteConfig(id);
        return ResponseEntity.ok(Map.of(
                "deleted", deleted,
                "configId", id
        ));
    }

    /**
     * 批量删除配置
     *
     * @param ids 配置ID列表
     * @return 删除结果
     */
    @DeleteMapping("/batch")
    @Operation(summary = "批量删除配置", description = "批量删除多个配置")
    public ResponseEntity<Map<String, Object>> deleteConfigs(
            @RequestBody @NotEmpty List<String> ids) {
        log.debug("Deleting {} configs", ids.size());
        long deletedCount = notificationConfigService.deleteConfigs(ids);
        return ResponseEntity.ok(Map.of(
                "deletedCount", deletedCount,
                "requestedCount", ids.size()
        ));
    }

    // ==================== 查询操作 ====================

    /**
     * 根据分类查询配置
     *
     * @param category 配置分类
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    @GetMapping("/category/{category}")
    @Operation(summary = "按分类查询配置", description = "根据配置分类查询配置列表")
    public ResponseEntity<Page<NotificationConfig>> getConfigsByCategory(
            @PathVariable ConfigCategory category,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting configs by category: {}", category);
        Page<NotificationConfig> configs = notificationConfigService.getConfigsByCategory(category, pageable);
        return ResponseEntity.ok(configs);
    }

    /**
     * 根据分类查询启用的配置
     *
     * @param category 配置分类
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    @GetMapping("/category/{category}/enabled")
    @Operation(summary = "按分类查询启用配置", description = "根据配置分类查询启用的配置列表")
    public ResponseEntity<Page<NotificationConfig>> getEnabledConfigsByCategory(
            @PathVariable ConfigCategory category,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting enabled configs by category: {}", category);
        Page<NotificationConfig> configs = notificationConfigService.getEnabledConfigsByCategory(category, pageable);
        return ResponseEntity.ok(configs);
    }

    /**
     * 根据配置类型查询配置
     *
     * @param configType 配置类型
     * @param pageable   分页参数
     * @return 配置分页列表
     */
    @GetMapping("/type/{configType}")
    @Operation(summary = "按类型查询配置", description = "根据配置类型查询配置列表")
    public ResponseEntity<Page<NotificationConfig>> getConfigsByType(
            @PathVariable ConfigType configType,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting configs by type: {}", configType);
        Page<NotificationConfig> configs = notificationConfigService.getConfigsByType(configType, pageable);
        return ResponseEntity.ok(configs);
    }

    /**
     * 根据配置级别查询配置
     *
     * @param configLevel 配置级别
     * @param pageable    分页参数
     * @return 配置分页列表
     */
    @GetMapping("/level/{configLevel}")
    @Operation(summary = "按级别查询配置", description = "根据配置级别查询配置列表")
    public ResponseEntity<Page<NotificationConfig>> getConfigsByLevel(
            @PathVariable ConfigLevel configLevel,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting configs by level: {}", configLevel);
        Page<NotificationConfig> configs = notificationConfigService.getConfigsByLevel(configLevel, pageable);
        return ResponseEntity.ok(configs);
    }

    /**
     * 根据配置范围查询配置
     *
     * @param scope    配置范围
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    @GetMapping("/scope/{scope}")
    @Operation(summary = "按范围查询配置", description = "根据配置范围查询配置列表")
    public ResponseEntity<Page<NotificationConfig>> getConfigsByScope(
            @PathVariable ConfigScope scope,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting configs by scope: {}", scope);
        Page<NotificationConfig> configs = notificationConfigService.getConfigsByScope(scope, pageable);
        return ResponseEntity.ok(configs);
    }

    /**
     * 查询启用的配置
     *
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    @GetMapping("/enabled")
    @Operation(summary = "查询启用配置", description = "查询所有启用的配置")
    public ResponseEntity<Page<NotificationConfig>> getEnabledConfigs(
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting enabled configs");
        Page<NotificationConfig> configs = notificationConfigService.getEnabledConfigs(pageable);
        return ResponseEntity.ok(configs);
    }

    /**
     * 查询必需的配置
     *
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    @GetMapping("/required")
    @Operation(summary = "查询必需配置", description = "查询所有必需的配置")
    public ResponseEntity<Page<NotificationConfig>> getRequiredConfigs(
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting required configs");
        Page<NotificationConfig> configs = notificationConfigService.getRequiredConfigs(pageable);
        return ResponseEntity.ok(configs);
    }

    /**
     * 查询敏感的配置
     *
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    @GetMapping("/sensitive")
    @Operation(summary = "查询敏感配置", description = "查询所有敏感的配置")
    public ResponseEntity<Page<NotificationConfig>> getSensitiveConfigs(
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting sensitive configs");
        Page<NotificationConfig> configs = notificationConfigService.getSensitiveConfigs(pageable);
        return ResponseEntity.ok(configs);
    }

    /**
     * 根据标签查询配置
     *
     * @param tag      标签
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    @GetMapping("/tag/{tag}")
    @Operation(summary = "按标签查询配置", description = "根据标签查询配置列表")
    public ResponseEntity<Page<NotificationConfig>> getConfigsByTag(
            @PathVariable @NotBlank String tag,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting configs by tag: {}", tag);
        Page<NotificationConfig> configs = notificationConfigService.getConfigsByTag(tag, pageable);
        return ResponseEntity.ok(configs);
    }

    /**
     * 查询过期的配置
     *
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    @GetMapping("/expired")
    @Operation(summary = "查询过期配置", description = "查询所有已过期的配置")
    public ResponseEntity<Page<NotificationConfig>> getExpiredConfigs(
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting expired configs");
        Page<NotificationConfig> configs = notificationConfigService.getExpiredConfigs(pageable);
        return ResponseEntity.ok(configs);
    }

    /**
     * 查询即将过期的配置
     *
     * @param days     天数
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    @GetMapping("/expiring")
    @Operation(summary = "查询即将过期配置", description = "查询即将过期的配置")
    public ResponseEntity<Page<NotificationConfig>> getExpiringConfigs(
            @RequestParam(defaultValue = "7") int days,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting expiring configs within {} days", days);
        Page<NotificationConfig> configs = notificationConfigService.getExpiringConfigs(days, pageable);
        return ResponseEntity.ok(configs);
    }

    /**
     * 搜索配置
     *
     * @param keyword  关键词
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    @GetMapping("/search")
    @Operation(summary = "搜索配置", description = "根据关键词搜索配置")
    public ResponseEntity<Page<NotificationConfig>> searchConfigs(
            @RequestParam @NotBlank String keyword,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Searching configs with keyword: {}", keyword);
        Page<NotificationConfig> configs = notificationConfigService.searchConfigs(keyword, pageable);
        return ResponseEntity.ok(configs);
    }

    // ==================== 配置值操作 ====================

    /**
     * 获取配置值
     *
     * @param configCode 配置编码
     * @return 配置值
     */
    @GetMapping("/value/{configCode}")
    @Operation(summary = "获取配置值", description = "根据配置编码获取配置值")
    public ResponseEntity<Map<String, Object>> getConfigValue(
            @PathVariable @NotBlank String configCode) {
        log.debug("Getting config value for: {}", configCode);
        String value = notificationConfigService.getConfigValue(configCode);
        return ResponseEntity.ok(Map.of(
                "configCode", configCode,
                "value", value != null ? value : ""
        ));
    }

    /**
     * 设置配置值
     *
     * @param configCode 配置编码
     * @param request    请求体
     * @return 设置结果
     */
    @PutMapping("/value/{configCode}")
    @Operation(summary = "设置配置值", description = "设置指定配置的值")
    public ResponseEntity<Map<String, Object>> setConfigValue(
            @PathVariable @NotBlank String configCode,
            @RequestBody Map<String, String> request) {
        log.debug("Setting config value for: {}", configCode);
        String value = request.get("value");
        boolean success = notificationConfigService.setConfigValue(configCode, value);
        return ResponseEntity.ok(Map.of(
                "success", success,
                "configCode", configCode,
                "value", value
        ));
    }

    /**
     * 批量设置配置值
     *
     * @param configValues 配置值映射
     * @return 设置结果
     */
    @PutMapping("/values")
    @Operation(summary = "批量设置配置值", description = "批量设置多个配置的值")
    public ResponseEntity<Map<String, Object>> setConfigValues(
            @RequestBody @NotEmpty Map<String, String> configValues) {
        log.debug("Setting {} config values", configValues.size());
        int successCount = notificationConfigService.setConfigValues(configValues);
        return ResponseEntity.ok(Map.of(
                "successCount", successCount,
                "totalCount", configValues.size()
        ));
    }

    /**
     * 重置配置值
     *
     * @param configCode 配置编码
     * @return 重置结果
     */
    @PostMapping("/reset/{configCode}")
    @Operation(summary = "重置配置值", description = "重置配置值为默认值")
    public ResponseEntity<Map<String, Object>> resetConfigValue(
            @PathVariable @NotBlank String configCode) {
        log.debug("Resetting config value for: {}", configCode);
        boolean success = notificationConfigService.resetConfigValue(configCode);
        return ResponseEntity.ok(Map.of(
                "success", success,
                "configCode", configCode
        ));
    }

    // ==================== 配置验证 ====================

    /**
     * 验证配置
     *
     * @param config 配置信息
     * @return 验证结果
     */
    @PostMapping("/validate")
    @Operation(summary = "验证配置", description = "验证配置信息的有效性")
    public ResponseEntity<Map<String, String>> validateConfig(
            @Valid @RequestBody NotificationConfig config) {
        log.debug("Validating config: {}", config.getConfigCode());
        Map<String, String> validationResult = notificationConfigService.validateConfig(config);
        return ResponseEntity.ok(validationResult);
    }

    /**
     * 验证配置值
     *
     * @param configCode 配置编码
     * @param request    请求体
     * @return 验证结果
     */
    @PostMapping("/validate-value/{configCode}")
    @Operation(summary = "验证配置值", description = "验证配置值的有效性")
    public ResponseEntity<Map<String, String>> validateConfigValue(
            @PathVariable @NotBlank String configCode,
            @RequestBody Map<String, String> request) {
        log.debug("Validating config value for: {}", configCode);
        String value = request.get("value");
        Map<String, String> validationResult = notificationConfigService.validateConfigValue(configCode, value);
        return ResponseEntity.ok(validationResult);
    }

    /**
     * 检查配置编码是否存在
     *
     * @param configCode 配置编码
     * @return 检查结果
     */
    @GetMapping("/exists/{configCode}")
    @Operation(summary = "检查配置编码", description = "检查配置编码是否已存在")
    public ResponseEntity<Map<String, Object>> checkConfigCodeExists(
            @PathVariable @NotBlank String configCode) {
        log.debug("Checking if config code exists: {}", configCode);
        boolean exists = notificationConfigService.existsConfigCode(configCode);
        return ResponseEntity.ok(Map.of(
                "configCode", configCode,
                "exists", exists
        ));
    }

    // ==================== 配置状态管理 ====================

    /**
     * 启用配置
     *
     * @param configCode 配置编码
     * @return 启用结果
     */
    @PostMapping("/enable/{configCode}")
    @Operation(summary = "启用配置", description = "启用指定的配置")
    public ResponseEntity<Map<String, Object>> enableConfig(
            @PathVariable @NotBlank String configCode) {
        log.debug("Enabling config: {}", configCode);
        boolean success = notificationConfigService.enableConfig(configCode);
        return ResponseEntity.ok(Map.of(
                "success", success,
                "configCode", configCode,
                "action", "enable"
        ));
    }

    /**
     * 禁用配置
     *
     * @param configCode 配置编码
     * @return 禁用结果
     */
    @PostMapping("/disable/{configCode}")
    @Operation(summary = "禁用配置", description = "禁用指定的配置")
    public ResponseEntity<Map<String, Object>> disableConfig(
            @PathVariable @NotBlank String configCode) {
        log.debug("Disabling config: {}", configCode);
        boolean success = notificationConfigService.disableConfig(configCode);
        return ResponseEntity.ok(Map.of(
                "success", success,
                "configCode", configCode,
                "action", "disable"
        ));
    }

    /**
     * 切换配置状态
     *
     * @param configCode 配置编码
     * @return 切换结果
     */
    @PostMapping("/toggle/{configCode}")
    @Operation(summary = "切换配置状态", description = "切换配置的启用/禁用状态")
    public ResponseEntity<Map<String, Object>> toggleConfigStatus(
            @PathVariable @NotBlank String configCode) {
        log.debug("Toggling config status: {}", configCode);
        boolean newStatus = notificationConfigService.toggleConfigStatus(configCode);
        return ResponseEntity.ok(Map.of(
                "configCode", configCode,
                "enabled", newStatus,
                "action", "toggle"
        ));
    }

    // ==================== 配置统计 ====================

    /**
     * 获取配置统计信息
     *
     * @return 统计信息
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取配置统计", description = "获取配置的统计信息")
    public ResponseEntity<Map<String, Object>> getConfigStatistics() {
        log.debug("Getting config statistics");
        Map<String, Object> statistics = notificationConfigService.getConfigStatistics();
        return ResponseEntity.ok(statistics);
    }

    /**
     * 根据分类统计配置数量
     *
     * @return 分类统计结果
     */
    @GetMapping("/statistics/category")
    @Operation(summary = "按分类统计配置", description = "按配置分类统计配置数量")
    public ResponseEntity<Map<ConfigCategory, Long>> getConfigCountByCategory() {
        log.debug("Getting config count by category");
        Map<ConfigCategory, Long> statistics = notificationConfigService.getConfigCountByCategory();
        return ResponseEntity.ok(statistics);
    }

    /**
     * 根据类型统计配置数量
     *
     * @return 类型统计结果
     */
    @GetMapping("/statistics/type")
    @Operation(summary = "按类型统计配置", description = "按配置类型统计配置数量")
    public ResponseEntity<Map<ConfigType, Long>> getConfigCountByType() {
        log.debug("Getting config count by type");
        Map<ConfigType, Long> statistics = notificationConfigService.getConfigCountByType();
        return ResponseEntity.ok(statistics);
    }

    // ==================== 配置导入导出 ====================

    /**
     * 导出配置
     *
     * @param category 配置分类（可选）
     * @param format   导出格式
     * @return 导出结果
     */
    @GetMapping("/export")
    @Operation(summary = "导出配置", description = "导出配置数据")
    public ResponseEntity<Map<String, Object>> exportConfigs(
            @RequestParam(required = false) ConfigCategory category,
            @RequestParam(defaultValue = "json") String format) {
        log.debug("Exporting configs with category: {}, format: {}", category, format);
        Map<String, Object> exportResult = notificationConfigService.exportConfigs(category, format);
        return ResponseEntity.ok(exportResult);
    }

    /**
     * 导入配置
     *
     * @param request 导入请求
     * @return 导入结果
     */
    @PostMapping("/import")
    @Operation(summary = "导入配置", description = "导入配置数据")
    public ResponseEntity<Map<String, Object>> importConfigs(
            @RequestBody Map<String, Object> request) {
        log.debug("Importing configs");
        String configData = (String) request.get("data");
        String format = (String) request.getOrDefault("format", "json");
        boolean overwrite = (Boolean) request.getOrDefault("overwrite", false);
        
        Map<String, Object> importResult = notificationConfigService.importConfigs(configData, format, overwrite);
        return ResponseEntity.ok(importResult);
    }

    // ==================== 配置清理维护 ====================

    /**
     * 清理过期配置
     *
     * @return 清理结果
     */
    @PostMapping("/cleanup/expired")
    @Operation(summary = "清理过期配置", description = "清理已过期的配置")
    public ResponseEntity<Map<String, Object>> cleanupExpiredConfigs() {
        log.debug("Cleaning up expired configs");
        Map<String, Object> cleanupResult = notificationConfigService.cleanupExpiredConfigs();
        return ResponseEntity.ok(cleanupResult);
    }

    /**
     * 检查配置健康状态
     *
     * @return 健康状态
     */
    @GetMapping("/health")
    @Operation(summary = "检查配置健康状态", description = "检查配置系统的健康状态")
    public ResponseEntity<Map<String, Object>> checkConfigHealth() {
        log.debug("Checking config health");
        Map<String, Object> healthStatus = notificationConfigService.checkConfigHealth();
        return ResponseEntity.ok(healthStatus);
    }

    /**
     * 获取配置告警信息
     *
     * @return 告警信息
     */
    @GetMapping("/alerts")
    @Operation(summary = "获取配置告警", description = "获取配置相关的告警信息")
    public ResponseEntity<List<Map<String, Object>>> getConfigAlerts() {
        log.debug("Getting config alerts");
        List<Map<String, Object>> alerts = notificationConfigService.getConfigAlerts();
        return ResponseEntity.ok(alerts);
    }

    // ==================== 高级功能 ====================

    /**
     * 智能推荐配置值
     *
     * @param configCode 配置编码
     * @return 推荐值列表
     */
    @GetMapping("/recommend/{configCode}")
    @Operation(summary = "推荐配置值", description = "智能推荐配置值")
    public ResponseEntity<List<String>> recommendConfigValues(
            @PathVariable @NotBlank String configCode) {
        log.debug("Recommending config values for: {}", configCode);
        List<String> recommendations = notificationConfigService.recommendConfigValues(configCode);
        return ResponseEntity.ok(recommendations);
    }

    /**
     * 获取优化建议
     *
     * @return 优化建议列表
     */
    @GetMapping("/optimization-suggestions")
    @Operation(summary = "获取优化建议", description = "获取配置优化建议")
    public ResponseEntity<List<Map<String, Object>>> getOptimizationSuggestions() {
        log.debug("Getting config optimization suggestions");
        List<Map<String, Object>> suggestions = notificationConfigService.getConfigOptimizationSuggestions();
        return ResponseEntity.ok(suggestions);
    }
}