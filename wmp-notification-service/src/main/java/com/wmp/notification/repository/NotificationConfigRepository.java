package com.wmp.notification.repository;

import com.wmp.notification.entity.NotificationConfig;
import com.wmp.notification.entity.NotificationConfig.ConfigCategory;
import com.wmp.notification.entity.NotificationConfig.ConfigType;
import com.wmp.notification.entity.NotificationConfig.ConfigLevel;
import com.wmp.notification.entity.NotificationConfig.ConfigScope;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 通知配置数据访问层接口
 * 提供通知配置相关的数据库操作方法
 *
 * @author WMP Team
 * @version 1.0
 * @since 2024-01-01
 */
@Repository
public interface NotificationConfigRepository extends MongoRepository<NotificationConfig, String> {

    /**
     * 根据配置编码查询配置
     *
     * @param configCode 配置编码
     * @return 配置信息
     */
    Optional<NotificationConfig> findByConfigCode(String configCode);

    /**
     * 根据配置编码查询启用的配置
     *
     * @param configCode 配置编码
     * @return 配置信息
     */
    @Query("{'configCode': ?0, 'enabled': true}")
    Optional<NotificationConfig> findByConfigCodeAndEnabled(String configCode);

    /**
     * 根据配置分类查询配置列表
     *
     * @param category 配置分类
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    Page<NotificationConfig> findByCategory(ConfigCategory category, Pageable pageable);

    /**
     * 根据配置分类查询启用的配置列表
     *
     * @param category 配置分类
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    @Query("{'category': ?0, 'enabled': true}")
    Page<NotificationConfig> findByCategoryAndEnabled(ConfigCategory category, Pageable pageable);

    /**
     * 根据配置类型查询配置列表
     *
     * @param configType 配置类型
     * @param pageable   分页参数
     * @return 配置分页列表
     */
    Page<NotificationConfig> findByConfigType(ConfigType configType, Pageable pageable);

    /**
     * 根据配置级别查询配置列表
     *
     * @param configLevel 配置级别
     * @param pageable    分页参数
     * @return 配置分页列表
     */
    Page<NotificationConfig> findByConfigLevel(ConfigLevel configLevel, Pageable pageable);

    /**
     * 根据配置范围查询配置列表
     *
     * @param scope    配置范围
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    Page<NotificationConfig> findByScope(ConfigScope scope, Pageable pageable);

    /**
     * 查询启用的配置列表
     *
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    Page<NotificationConfig> findByEnabled(Boolean enabled, Pageable pageable);

    /**
     * 查询必需的配置列表
     *
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    @Query("{'required': true}")
    Page<NotificationConfig> findRequiredConfigs(Pageable pageable);

    /**
     * 查询只读的配置列表
     *
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    @Query("{'readonly': true}")
    Page<NotificationConfig> findReadonlyConfigs(Pageable pageable);

    /**
     * 查询敏感的配置列表
     *
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    @Query("{'sensitive': true}")
    Page<NotificationConfig> findSensitiveConfigs(Pageable pageable);

    /**
     * 根据创建人查询配置列表
     *
     * @param createdBy 创建人
     * @param pageable  分页参数
     * @return 配置分页列表
     */
    Page<NotificationConfig> findByCreatedBy(String createdBy, Pageable pageable);

    /**
     * 根据更新人查询配置列表
     *
     * @param updatedBy 更新人
     * @param pageable  分页参数
     * @return 配置分页列表
     */
    Page<NotificationConfig> findByUpdatedBy(String updatedBy, Pageable pageable);

    /**
     * 根据标签查询配置列表
     *
     * @param tag      标签
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    @Query("{'tags': ?0}")
    Page<NotificationConfig> findByTag(String tag, Pageable pageable);

    /**
     * 根据多个标签查询配置列表
     *
     * @param tags     标签列表
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    @Query("{'tags': {'$in': ?0}}")
    Page<NotificationConfig> findByTagsIn(List<String> tags, Pageable pageable);

    /**
     * 根据版本号查询配置列表
     *
     * @param version  版本号
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    Page<NotificationConfig> findByVersion(Integer version, Pageable pageable);

    /**
     * 查询指定版本号以上的配置列表
     *
     * @param version  版本号
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    Page<NotificationConfig> findByVersionGreaterThan(Integer version, Pageable pageable);

    /**
     * 根据生效时间范围查询配置列表
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param pageable  分页参数
     * @return 配置分页列表
     */
    @Query("{'effectiveTime': {'$gte': ?0, '$lte': ?1}}")
    Page<NotificationConfig> findByEffectiveTimeBetween(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);

    /**
     * 根据失效时间范围查询配置列表
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param pageable  分页参数
     * @return 配置分页列表
     */
    @Query("{'expiryTime': {'$gte': ?0, '$lte': ?1}}")
    Page<NotificationConfig> findByExpiryTimeBetween(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);

    /**
     * 查询已过期的配置列表
     *
     * @param currentTime 当前时间
     * @param pageable    分页参数
     * @return 配置分页列表
     */
    @Query("{'expiryTime': {'$lt': ?0}}")
    Page<NotificationConfig> findExpiredConfigs(LocalDateTime currentTime, Pageable pageable);

    /**
     * 查询即将过期的配置列表
     *
     * @param currentTime 当前时间
     * @param futureTime  未来时间
     * @param pageable    分页参数
     * @return 配置分页列表
     */
    @Query("{'expiryTime': {'$gte': ?0, '$lte': ?1}}")
    Page<NotificationConfig> findExpiringConfigs(LocalDateTime currentTime, LocalDateTime futureTime, Pageable pageable);

    /**
     * 查询有效的配置列表（已生效且未过期）
     *
     * @param currentTime 当前时间
     * @param pageable    分页参数
     * @return 配置分页列表
     */
    @Query("{'enabled': true, '$or': [{'effectiveTime': null}, {'effectiveTime': {'$lte': ?0}}], '$or': [{'expiryTime': null}, {'expiryTime': {'$gt': ?0}}]}")
    Page<NotificationConfig> findValidConfigs(LocalDateTime currentTime, Pageable pageable);

    /**
     * 根据创建时间范围查询配置列表
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param pageable  分页参数
     * @return 配置分页列表
     */
    Page<NotificationConfig> findByCreatedTimeBetween(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);

    /**
     * 根据更新时间范围查询配置列表
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param pageable  分页参数
     * @return 配置分页列表
     */
    Page<NotificationConfig> findByUpdatedTimeBetween(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);

    /**
     * 根据配置名称模糊查询
     *
     * @param configName 配置名称
     * @param pageable   分页参数
     * @return 配置分页列表
     */
    @Query("{'configName': {'$regex': ?0, '$options': 'i'}}")
    Page<NotificationConfig> findByConfigNameContainingIgnoreCase(String configName, Pageable pageable);

    /**
     * 根据描述模糊查询
     *
     * @param description 描述
     * @param pageable    分页参数
     * @return 配置分页列表
     */
    @Query("{'description': {'$regex': ?0, '$options': 'i'}}")
    Page<NotificationConfig> findByDescriptionContainingIgnoreCase(String description, Pageable pageable);

    /**
     * 根据配置编码模糊查询
     *
     * @param configCode 配置编码
     * @param pageable   分页参数
     * @return 配置分页列表
     */
    @Query("{'configCode': {'$regex': ?0, '$options': 'i'}}")
    Page<NotificationConfig> findByConfigCodeContainingIgnoreCase(String configCode, Pageable pageable);

    /**
     * 多条件搜索配置
     *
     * @param keyword  关键词（匹配名称、编码、描述）
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    @Query("{'$or': [{'configName': {'$regex': ?0, '$options': 'i'}}, {'configCode': {'$regex': ?0, '$options': 'i'}}, {'description': {'$regex': ?0, '$options': 'i'}}]}")
    Page<NotificationConfig> searchConfigs(String keyword, Pageable pageable);

    /**
     * 根据排序顺序查询配置列表
     *
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    @Query(value = "{}", sort = "{'sortOrder': 1, 'configName': 1}")
    Page<NotificationConfig> findAllOrderBySortOrder(Pageable pageable);

    /**
     * 根据分类和排序顺序查询配置列表
     *
     * @param category 配置分类
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    @Query(value = "{'category': ?0}", sort = "{'sortOrder': 1, 'configName': 1}")
    Page<NotificationConfig> findByCategoryOrderBySortOrder(ConfigCategory category, Pageable pageable);

    /**
     * 检查配置编码是否存在
     *
     * @param configCode 配置编码
     * @return 是否存在
     */
    boolean existsByConfigCode(String configCode);

    /**
     * 检查配置编码是否存在（排除指定ID）
     *
     * @param configCode 配置编码
     * @param id         排除的ID
     * @return 是否存在
     */
    boolean existsByConfigCodeAndIdNot(String configCode, String id);

    /**
     * 统计指定分类的配置数量
     *
     * @param category 配置分类
     * @return 配置数量
     */
    long countByCategory(ConfigCategory category);

    /**
     * 统计启用的配置数量
     *
     * @return 配置数量
     */
    @Query(value = "{'enabled': true}", count = true)
    long countEnabledConfigs();

    /**
     * 统计必需的配置数量
     *
     * @return 配置数量
     */
    @Query(value = "{'required': true}", count = true)
    long countRequiredConfigs();

    /**
     * 统计敏感的配置数量
     *
     * @return 配置数量
     */
    @Query(value = "{'sensitive': true}", count = true)
    long countSensitiveConfigs();

    /**
     * 统计已过期的配置数量
     *
     * @param currentTime 当前时间
     * @return 配置数量
     */
    @Query(value = "{'expiryTime': {'$lt': ?0}}", count = true)
    long countExpiredConfigs(LocalDateTime currentTime);

    /**
     * 统计即将过期的配置数量
     *
     * @param currentTime 当前时间
     * @param futureTime  未来时间
     * @return 配置数量
     */
    @Query(value = "{'expiryTime': {'$gte': ?0, '$lte': ?1}}", count = true)
    long countExpiringConfigs(LocalDateTime currentTime, LocalDateTime futureTime);

    /**
     * 根据配置级别统计配置数量
     *
     * @param configLevel 配置级别
     * @return 配置数量
     */
    long countByConfigLevel(ConfigLevel configLevel);

    /**
     * 根据配置类型统计配置数量
     *
     * @param configType 配置类型
     * @return 配置数量
     */
    long countByConfigType(ConfigType configType);

    /**
     * 根据创建人统计配置数量
     *
     * @param createdBy 创建人
     * @return 配置数量
     */
    long countByCreatedBy(String createdBy);

    /**
     * 删除过期的配置
     *
     * @param currentTime 当前时间
     * @return 删除数量
     */
    @Query(delete = true, value = "{'expiryTime': {'$lt': ?0}, 'required': false}")
    long deleteExpiredConfigs(LocalDateTime currentTime);

    /**
     * 删除指定分类的配置
     *
     * @param category 配置分类
     * @return 删除数量
     */
    @Query(delete = true, value = "{'category': ?0, 'required': false}")
    long deleteByCategory(ConfigCategory category);

    /**
     * 删除指定创建人的配置
     *
     * @param createdBy 创建人
     * @return 删除数量
     */
    @Query(delete = true, value = "{'createdBy': ?0, 'required': false}")
    long deleteByCreatedBy(String createdBy);

    /**
     * 查询所有分类列表
     *
     * @return 分类列表
     */
    @Query(value = "{}", fields = "{'category': 1}")
    List<ConfigCategory> findAllCategories();

    /**
     * 查询所有配置级别列表
     *
     * @return 配置级别列表
     */
    @Query(value = "{}", fields = "{'configLevel': 1}")
    List<ConfigLevel> findAllConfigLevels();

    /**
     * 查询所有配置类型列表
     *
     * @return 配置类型列表
     */
    @Query(value = "{}", fields = "{'configType': 1}")
    List<ConfigType> findAllConfigTypes();

    /**
     * 查询所有标签列表
     *
     * @return 标签列表
     */
    @Query(value = "{}", fields = "{'tags': 1}")
    List<String> findAllTags();

    /**
     * 查询指定分类下的所有配置编码
     *
     * @param category 配置分类
     * @return 配置编码列表
     */
    @Query(value = "{'category': ?0}", fields = "{'configCode': 1}")
    List<String> findConfigCodesByCategory(ConfigCategory category);

    /**
     * 查询依赖指定配置的配置列表
     *
     * @param configCode 被依赖的配置编码
     * @param pageable   分页参数
     * @return 配置分页列表
     */
    @Query("{'dependencies': ?0}")
    Page<NotificationConfig> findByDependency(String configCode, Pageable pageable);

    /**
     * 查询有依赖关系的配置列表
     *
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    @Query("{'dependencies': {'$exists': true, '$ne': []}}")
    Page<NotificationConfig> findConfigsWithDependencies(Pageable pageable);

    /**
     * 查询无依赖关系的配置列表
     *
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    @Query("{'$or': [{'dependencies': {'$exists': false}}, {'dependencies': []}]}")
    Page<NotificationConfig> findConfigsWithoutDependencies(Pageable pageable);

    /**
     * 根据扩展属性查询配置列表
     *
     * @param key      属性键
     * @param value    属性值
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    @Query("{'extendedProperties.?0': ?1}")
    Page<NotificationConfig> findByExtendedProperty(String key, Object value, Pageable pageable);

    /**
     * 查询有扩展属性的配置列表
     *
     * @param pageable 分页参数
     * @return 配置分页列表
     */
    @Query("{'extendedProperties': {'$exists': true, '$ne': {}}}")
    Page<NotificationConfig> findConfigsWithExtendedProperties(Pageable pageable);
}