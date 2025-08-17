package com.wmp.notification.service;

import com.wmp.notification.entity.NotificationConfig;
import com.wmp.notification.entity.NotificationConfig.ConfigCategory;
import com.wmp.notification.entity.NotificationConfig.ConfigType;
import com.wmp.notification.entity.NotificationConfig.ConfigLevel;
import com.wmp.notification.entity.NotificationConfig.ConfigScope;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 通知配置服务接口
 * 提供通知配置相关的业务逻辑操作
 *
 * @author WMP Team
 * @version 1.0
 * @since 2024-01-01
 */
public interface NotificationConfigService {

    // ==================== 基础CRUD操作 ====================

    /**
     * 创建配置
     *
     * @param config 配置信息
     * @return 创建的配置
     */
    NotificationConfig createConfig(NotificationConfig config);

    /**
     * 批量创建配置
     *
     * @param configs 配置列表
     * @return 创建的配置列表
     */
    List<NotificationConfig> createConfigs(List<NotificationConfig> configs);

    /**
     * 根据ID查询配置
     *
     * @param id 配置ID
     * @return 配置信息
     */
    Optional<NotificationConfig> getConfigById(String id);

    /**
     * 根据配置编码查询配置
     *
     * @param configCode 配置编码
     * @return 配置信息
     */
    Optional<NotificationConfig> getConfigByCode(String configCode);

    /**
     * 根据配置编码查询有效配置
     *
     * @param configCode 配置编码
     * @return 配置信息
     */
    Optional<NotificationConfig> getValidConfigByCode(String configCode);

    /**
     * 查询所有配置
     *
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    Page<NotificationConfig> getAllConfigs(Pageable pageable);

    /**
     * 更新配置
     *
     * @param config 配置信息
     * @return 更新的配置
     */
    NotificationConfig updateConfig(NotificationConfig config);

    /**
     * 批量更新配置
     *
     * @param configs 配置列表
     * @return 更新的配置列表
     */
    List<NotificationConfig> updateConfigs(List<NotificationConfig> configs);

    /**
     * 删除配置
     *
     * @param id 配置ID
     * @return 是否删除成功
     */
    boolean deleteConfig(String id);

    /**
     * 批量删除配置
     *
     * @param ids 配置ID列表
     * @return 删除数量
     */
    long deleteConfigs(List<String> ids);

    // ==================== 查询操作 ====================

    /**
     * 根据分类查询配置
     *
     * @param category 配置分类
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    Page<NotificationConfig> getConfigsByCategory(ConfigCategory category, Pageable pageable);

    /**
     * 根据分类查询启用的配置
     *
     * @param category 配置分类
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    Page<NotificationConfig> getEnabledConfigsByCategory(ConfigCategory category, Pageable pageable);

    /**
     * 根据配置类型查询配置
     *
     * @param configType 配置类型
     * @param pageable   分页参数
     * @return 配置分页列表
     */
    Page<NotificationConfig> getConfigsByType(ConfigType configType, Pageable pageable);

    /**
     * 根据配置级别查询配置
     *
     * @param configLevel 配置级别
     * @param pageable    分页参数
     * @return 配置分页列表
     */
    Page<NotificationConfig> getConfigsByLevel(ConfigLevel configLevel, Pageable pageable);

    /**
     * 根据配置范围查询配置
     *
     * @param scope    配置范围
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    Page<NotificationConfig> getConfigsByScope(ConfigScope scope, Pageable pageable);

    /**
     * 查询启用的配置
     *
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    Page<NotificationConfig> getEnabledConfigs(Pageable pageable);

    /**
     * 查询必需的配置
     *
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    Page<NotificationConfig> getRequiredConfigs(Pageable pageable);

    /**
     * 查询只读的配置
     *
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    Page<NotificationConfig> getReadonlyConfigs(Pageable pageable);

    /**
     * 查询敏感的配置
     *
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    Page<NotificationConfig> getSensitiveConfigs(Pageable pageable);

    /**
     * 根据标签查询配置
     *
     * @param tag      标签
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    Page<NotificationConfig> getConfigsByTag(String tag, Pageable pageable);

    /**
     * 根据多个标签查询配置
     *
     * @param tags     标签列表
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    Page<NotificationConfig> getConfigsByTags(List<String> tags, Pageable pageable);

    /**
     * 根据创建人查询配置
     *
     * @param createdBy 创建人
     * @param pageable  分页参数
     * @return 配置分页列表
     */
    Page<NotificationConfig> getConfigsByCreatedBy(String createdBy, Pageable pageable);

    /**
     * 查询过期的配置
     *
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    Page<NotificationConfig> getExpiredConfigs(Pageable pageable);

    /**
     * 查询即将过期的配置
     *
     * @param days     天数
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    Page<NotificationConfig> getExpiringConfigs(int days, Pageable pageable);

    /**
     * 查询有效的配置
     *
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    Page<NotificationConfig> getValidConfigs(Pageable pageable);

    /**
     * 搜索配置
     *
     * @param keyword  关键词
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    Page<NotificationConfig> searchConfigs(String keyword, Pageable pageable);

    /**
     * 根据时间范围查询配置
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param pageable  分页参数
     * @return 配置分页列表
     */
    Page<NotificationConfig> getConfigsByTimeRange(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);

    // ==================== 配置值操作 ====================

    /**
     * 获取配置值
     *
     * @param configCode 配置编码
     * @return 配置值
     */
    String getConfigValue(String configCode);

    /**
     * 获取配置值（带默认值）
     *
     * @param configCode   配置编码
     * @param defaultValue 默认值
     * @return 配置值
     */
    String getConfigValue(String configCode, String defaultValue);

    /**
     * 获取类型化的配置值
     *
     * @param configCode  配置编码
     * @param targetType  目标类型
     * @param <T>         泛型类型
     * @return 配置值
     */
    <T> T getTypedConfigValue(String configCode, Class<T> targetType);

    /**
     * 获取类型化的配置值（带默认值）
     *
     * @param configCode   配置编码
     * @param targetType   目标类型
     * @param defaultValue 默认值
     * @param <T>          泛型类型
     * @return 配置值
     */
    <T> T getTypedConfigValue(String configCode, Class<T> targetType, T defaultValue);

    /**
     * 设置配置值
     *
     * @param configCode 配置编码
     * @param value      配置值
     * @return 是否设置成功
     */
    boolean setConfigValue(String configCode, String value);

    /**
     * 批量设置配置值
     *
     * @param configValues 配置值映射
     * @return 设置成功的数量
     */
    int setConfigValues(Map<String, String> configValues);

    /**
     * 重置配置值为默认值
     *
     * @param configCode 配置编码
     * @return 是否重置成功
     */
    boolean resetConfigValue(String configCode);

    /**
     * 批量重置配置值为默认值
     *
     * @param configCodes 配置编码列表
     * @return 重置成功的数量
     */
    int resetConfigValues(List<String> configCodes);

    // ==================== 配置验证 ====================

    /**
     * 验证配置
     *
     * @param config 配置信息
     * @return 验证结果
     */
    Map<String, String> validateConfig(NotificationConfig config);

    /**
     * 验证配置值
     *
     * @param configCode 配置编码
     * @param value      配置值
     * @return 验证结果
     */
    Map<String, String> validateConfigValue(String configCode, String value);

    /**
     * 批量验证配置
     *
     * @param configs 配置列表
     * @return 验证结果映射
     */
    Map<String, Map<String, String>> validateConfigs(List<NotificationConfig> configs);

    /**
     * 检查配置编码是否存在
     *
     * @param configCode 配置编码
     * @return 是否存在
     */
    boolean existsConfigCode(String configCode);

    /**
     * 检查配置编码是否存在（排除指定ID）
     *
     * @param configCode 配置编码
     * @param excludeId  排除的ID
     * @return 是否存在
     */
    boolean existsConfigCode(String configCode, String excludeId);

    /**
     * 检查配置依赖关系
     *
     * @param configCode 配置编码
     * @return 依赖检查结果
     */
    Map<String, Object> checkConfigDependencies(String configCode);

    /**
     * 验证配置依赖关系
     *
     * @param config 配置信息
     * @return 验证结果
     */
    boolean validateConfigDependencies(NotificationConfig config);

    // ==================== 配置状态管理 ====================

    /**
     * 启用配置
     *
     * @param configCode 配置编码
     * @return 是否启用成功
     */
    boolean enableConfig(String configCode);

    /**
     * 禁用配置
     *
     * @param configCode 配置编码
     * @return 是否禁用成功
     */
    boolean disableConfig(String configCode);

    /**
     * 批量启用配置
     *
     * @param configCodes 配置编码列表
     * @return 启用成功的数量
     */
    int enableConfigs(List<String> configCodes);

    /**
     * 批量禁用配置
     *
     * @param configCodes 配置编码列表
     * @return 禁用成功的数量
     */
    int disableConfigs(List<String> configCodes);

    /**
     * 切换配置状态
     *
     * @param configCode 配置编码
     * @return 切换后的状态
     */
    boolean toggleConfigStatus(String configCode);

    // ==================== 配置版本管理 ====================

    /**
     * 创建配置版本
     *
     * @param configCode 配置编码
     * @return 新版本配置
     */
    NotificationConfig createConfigVersion(String configCode);

    /**
     * 获取配置版本历史
     *
     * @param configCode 配置编码
     * @param pageable   分页参数
     * @return 版本历史列表
     */
    Page<NotificationConfig> getConfigVersionHistory(String configCode, Pageable pageable);

    /**
     * 回滚配置版本
     *
     * @param configCode 配置编码
     * @param version    目标版本
     * @return 回滚后的配置
     */
    NotificationConfig rollbackConfigVersion(String configCode, Integer version);

    /**
     * 比较配置版本
     *
     * @param configCode 配置编码
     * @param version1   版本1
     * @param version2   版本2
     * @return 比较结果
     */
    Map<String, Object> compareConfigVersions(String configCode, Integer version1, Integer version2);

    // ==================== 配置导入导出 ====================

    /**
     * 导出配置
     *
     * @param category 配置分类（可选）
     * @param format   导出格式
     * @return 导出结果
     */
    Map<String, Object> exportConfigs(ConfigCategory category, String format);

    /**
     * 导入配置
     *
     * @param configData 配置数据
     * @param format     导入格式
     * @param overwrite  是否覆盖已存在的配置
     * @return 导入结果
     */
    Map<String, Object> importConfigs(String configData, String format, boolean overwrite);

    /**
     * 备份配置
     *
     * @param category 配置分类（可选）
     * @return 备份结果
     */
    Map<String, Object> backupConfigs(ConfigCategory category);

    /**
     * 恢复配置
     *
     * @param backupData 备份数据
     * @return 恢复结果
     */
    Map<String, Object> restoreConfigs(String backupData);

    // ==================== 配置统计 ====================

    /**
     * 获取配置统计信息
     *
     * @return 统计信息
     */
    Map<String, Object> getConfigStatistics();

    /**
     * 根据分类统计配置数量
     *
     * @return 分类统计结果
     */
    Map<ConfigCategory, Long> getConfigCountByCategory();

    /**
     * 根据类型统计配置数量
     *
     * @return 类型统计结果
     */
    Map<ConfigType, Long> getConfigCountByType();

    /**
     * 根据级别统计配置数量
     *
     * @return 级别统计结果
     */
    Map<ConfigLevel, Long> getConfigCountByLevel();

    /**
     * 获取配置使用情况统计
     *
     * @return 使用情况统计
     */
    Map<String, Object> getConfigUsageStatistics();

    // ==================== 配置清理维护 ====================

    /**
     * 清理过期配置
     *
     * @return 清理结果
     */
    Map<String, Object> cleanupExpiredConfigs();

    /**
     * 清理未使用的配置
     *
     * @param days 未使用天数
     * @return 清理结果
     */
    Map<String, Object> cleanupUnusedConfigs(int days);

    /**
     * 优化配置存储
     *
     * @return 优化结果
     */
    Map<String, Object> optimizeConfigStorage();

    /**
     * 检查配置完整性
     *
     * @return 检查结果
     */
    Map<String, Object> checkConfigIntegrity();

    /**
     * 修复配置数据
     *
     * @return 修复结果
     */
    Map<String, Object> repairConfigData();

    // ==================== 配置监控告警 ====================

    /**
     * 检查配置健康状态
     *
     * @return 健康状态
     */
    Map<String, Object> checkConfigHealth();

    /**
     * 获取配置告警信息
     *
     * @return 告警信息
     */
    List<Map<String, Object>> getConfigAlerts();

    /**
     * 检查配置性能
     *
     * @return 性能指标
     */
    Map<String, Object> checkConfigPerformance();

    /**
     * 获取配置变更历史
     *
     * @param configCode 配置编码
     * @param pageable   分页参数
     * @return 变更历史
     */
    Page<Map<String, Object>> getConfigChangeHistory(String configCode, Pageable pageable);

    // ==================== 高级功能 ====================

    /**
     * 智能推荐配置值
     *
     * @param configCode 配置编码
     * @return 推荐值列表
     */
    List<String> recommendConfigValues(String configCode);

    /**
     * 分析配置使用模式
     *
     * @param configCode 配置编码
     * @return 使用模式分析
     */
    Map<String, Object> analyzeConfigUsagePattern(String configCode);

    /**
     * 预测配置变更影响
     *
     * @param configCode 配置编码
     * @param newValue   新值
     * @return 影响分析
     */
    Map<String, Object> predictConfigChangeImpact(String configCode, String newValue);

    /**
     * 优化配置建议
     *
     * @return 优化建议列表
     */
    List<Map<String, Object>> getConfigOptimizationSuggestions();

    /**
     * 自动调优配置
     *
     * @param category 配置分类
     * @return 调优结果
     */
    Map<String, Object> autoTuneConfigs(ConfigCategory category);
}