package com.wmp.notification.repository;

import com.wmp.notification.entity.NotificationTemplate;
import com.wmp.notification.entity.NotificationTemplate.TemplateStatus;
import com.wmp.notification.entity.NotificationTemplate.TemplateEngineType;
import com.wmp.notification.entity.Notification.NotificationType;
import com.wmp.notification.entity.Notification.NotificationChannel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 通知模板数据访问层接口
 * 提供通知模板相关的数据库操作方法
 *
 * @author WMP Team
 * @version 1.0
 * @since 2024-01-01
 */
@Repository
public interface NotificationTemplateRepository extends JpaRepository<NotificationTemplate, String>, JpaSpecificationExecutor<NotificationTemplate> {

    /**
     * 根据模板编码查询模板
     *
     * @param templateCode 模板编码
     * @return 模板信息
     */
    Optional<NotificationTemplate> findByTemplateCode(String templateCode);

    /**
     * 根据模板编码和状态查询模板
     *
     * @param templateCode 模板编码
     * @param status       模板状态
     * @return 模板信息
     */
    Optional<NotificationTemplate> findByTemplateCodeAndStatus(String templateCode, TemplateStatus status);

    /**
     * 根据通知类型查询模板列表
     *
     * @param notificationType 通知类型
     * @param pageable         分页参数
     * @return 模板分页列表
     */
    Page<NotificationTemplate> findByNotificationType(NotificationType notificationType, Pageable pageable);

    /**
     * 根据通知类型和状态查询模板列表
     *
     * @param notificationType 通知类型
     * @param status           模板状态
     * @param pageable         分页参数
     * @return 模板分页列表
     */
    Page<NotificationTemplate> findByNotificationTypeAndStatus(NotificationType notificationType, TemplateStatus status, Pageable pageable);

    /**
     * 根据通知渠道查询模板列表
     *
     * @param channel  通知渠道
     * @param pageable 分页参数
     * @return 模板分页列表
     */
    @Query("SELECT t FROM NotificationTemplate t WHERE t.channels LIKE %:channel% ORDER BY t.createdTime DESC")
    Page<NotificationTemplate> findByChannel(@Param("channel") String channel, Pageable pageable);

    /**
     * 根据语言查询模板列表
     *
     * @param language 语言
     * @param pageable 分页参数
     * @return 模板分页列表
     */
    Page<NotificationTemplate> findByLanguage(String language, Pageable pageable);

    /**
     * 根据分类查询模板列表
     *
     * @param category 分类
     * @param pageable 分页参数
     * @return 模板分页列表
     */
    Page<NotificationTemplate> findByCategory(String category, Pageable pageable);

    /**
     * 根据状态查询模板列表
     *
     * @param status   模板状态
     * @param pageable 分页参数
     * @return 模板分页列表
     */
    Page<NotificationTemplate> findByStatus(TemplateStatus status, Pageable pageable);

    /**
     * 查询激活状态的模板列表
     *
     * @param pageable 分页参数
     * @return 激活模板分页列表
     */
    @Query("SELECT t FROM NotificationTemplate t WHERE t.status = 'ACTIVE' ORDER BY t.priority DESC, t.createdTime DESC")
    Page<NotificationTemplate> findActiveTemplates(Pageable pageable);

    /**
     * 根据通知类型和渠道查询默认模板
     *
     * @param notificationType 通知类型
     * @param channel          通知渠道
     * @return 默认模板
     */
    @Query("SELECT t FROM NotificationTemplate t WHERE t.notificationType = :notificationType AND t.channels LIKE %:channel% AND t.isDefault = true AND t.status = 'ACTIVE'")
    Optional<NotificationTemplate> findDefaultTemplate(@Param("notificationType") NotificationType notificationType, @Param("channel") String channel);

    /**
     * 根据模板引擎类型查询模板列表
     *
     * @param engineType 模板引擎类型
     * @param pageable   分页参数
     * @return 模板分页列表
     */
    Page<NotificationTemplate> findByEngineType(TemplateEngineType engineType, Pageable pageable);

    /**
     * 查询即将过期的模板
     *
     * @param expireTime 过期时间阈值
     * @param pageable   分页参数
     * @return 即将过期的模板列表
     */
    @Query("SELECT t FROM NotificationTemplate t WHERE t.expireTime IS NOT NULL AND t.expireTime <= :expireTime AND t.status = 'ACTIVE' ORDER BY t.expireTime ASC")
    Page<NotificationTemplate> findExpiringTemplates(@Param("expireTime") LocalDateTime expireTime, Pageable pageable);

    /**
     * 查询待审核的模板
     *
     * @param pageable 分页参数
     * @return 待审核模板列表
     */
    @Query("SELECT t FROM NotificationTemplate t WHERE t.status = 'PENDING_REVIEW' ORDER BY t.createdTime ASC")
    Page<NotificationTemplate> findPendingReviewTemplates(Pageable pageable);

    /**
     * 根据创建人查询模板列表
     *
     * @param createdBy 创建人
     * @param pageable  分页参数
     * @return 模板分页列表
     */
    Page<NotificationTemplate> findByCreatedBy(String createdBy, Pageable pageable);

    /**
     * 根据审核人查询模板列表
     *
     * @param reviewedBy 审核人
     * @param pageable   分页参数
     * @return 模板分页列表
     */
    Page<NotificationTemplate> findByReviewedBy(String reviewedBy, Pageable pageable);

    /**
     * 根据标签查询模板列表
     *
     * @param tag      标签
     * @param pageable 分页参数
     * @return 模板分页列表
     */
    @Query("SELECT t FROM NotificationTemplate t WHERE t.tags LIKE %:tag% ORDER BY t.createdTime DESC")
    Page<NotificationTemplate> findByTag(@Param("tag") String tag, Pageable pageable);

    /**
     * 查询热门模板（使用次数较多）
     *
     * @param minUsageCount 最小使用次数
     * @param pageable      分页参数
     * @return 热门模板列表
     */
    @Query("SELECT t FROM NotificationTemplate t WHERE t.usageCount >= :minUsageCount AND t.status = 'ACTIVE' ORDER BY t.usageCount DESC")
    Page<NotificationTemplate> findPopularTemplates(@Param("minUsageCount") Long minUsageCount, Pageable pageable);

    /**
     * 查询最近使用的模板
     *
     * @param recentTime 最近时间阈值
     * @param pageable   分页参数
     * @return 最近使用的模板列表
     */
    @Query("SELECT t FROM NotificationTemplate t WHERE t.lastUsedTime >= :recentTime AND t.status = 'ACTIVE' ORDER BY t.lastUsedTime DESC")
    Page<NotificationTemplate> findRecentlyUsedTemplates(@Param("recentTime") LocalDateTime recentTime, Pageable pageable);

    /**
     * 更新模板使用次数
     *
     * @param templateId   模板ID
     * @param lastUsedTime 最后使用时间
     * @return 更新的记录数
     */
    @Modifying
    @Query("UPDATE NotificationTemplate t SET t.usageCount = t.usageCount + 1, t.lastUsedTime = :lastUsedTime WHERE t.id = :templateId")
    int incrementUsageCount(@Param("templateId") String templateId, @Param("lastUsedTime") LocalDateTime lastUsedTime);

    /**
     * 更新模板状态
     *
     * @param templateId 模板ID
     * @param status     新状态
     * @param updateTime 更新时间
     * @return 更新的记录数
     */
    @Modifying
    @Query("UPDATE NotificationTemplate t SET t.status = :status, t.updatedTime = :updateTime WHERE t.id = :templateId")
    int updateStatus(@Param("templateId") String templateId, @Param("status") TemplateStatus status, @Param("updateTime") LocalDateTime updateTime);

    /**
     * 审核模板
     *
     * @param templateId     模板ID
     * @param status         审核状态
     * @param reviewedBy     审核人
     * @param reviewedTime   审核时间
     * @param reviewComments 审核意见
     * @return 更新的记录数
     */
    @Modifying
    @Query("UPDATE NotificationTemplate t SET t.status = :status, t.reviewedBy = :reviewedBy, t.reviewedTime = :reviewedTime, t.reviewComments = :reviewComments, t.updatedTime = :reviewedTime WHERE t.id = :templateId")
    int reviewTemplate(@Param("templateId") String templateId, @Param("status") TemplateStatus status, @Param("reviewedBy") String reviewedBy, @Param("reviewedTime") LocalDateTime reviewedTime, @Param("reviewComments") String reviewComments);

    /**
     * 设置默认模板
     *
     * @param templateId       模板ID
     * @param notificationType 通知类型
     * @param channel          通知渠道
     * @return 更新的记录数
     */
    @Modifying
    @Query("UPDATE NotificationTemplate t SET t.isDefault = CASE WHEN t.id = :templateId THEN true ELSE false END WHERE t.notificationType = :notificationType AND t.channels LIKE %:channel%")
    int setDefaultTemplate(@Param("templateId") String templateId, @Param("notificationType") NotificationType notificationType, @Param("channel") String channel);

    /**
     * 清理过期模板
     *
     * @param expireTime 过期时间阈值
     * @return 删除的记录数
     */
    @Modifying
    @Query("DELETE FROM NotificationTemplate t WHERE t.expireTime IS NOT NULL AND t.expireTime < :expireTime AND t.status != 'ACTIVE'")
    int deleteExpiredTemplates(@Param("expireTime") LocalDateTime expireTime);

    /**
     * 归档旧版本模板
     *
     * @param beforeTime 时间阈值
     * @return 更新的记录数
     */
    @Modifying
    @Query("UPDATE NotificationTemplate t SET t.status = 'ARCHIVED' WHERE t.status = 'INACTIVE' AND t.updatedTime < :beforeTime")
    int archiveOldTemplates(@Param("beforeTime") LocalDateTime beforeTime);

    /**
     * 统计模板使用情况
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 使用统计结果 [模板总数, 活跃模板数, 总使用次数]
     */
    @Query("SELECT COUNT(t), SUM(CASE WHEN t.status = 'ACTIVE' THEN 1 ELSE 0 END), SUM(t.usageCount) FROM NotificationTemplate t WHERE t.createdTime BETWEEN :startTime AND :endTime")
    Object[] getUsageStatistics(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 检查模板编码是否存在
     *
     * @param templateCode 模板编码
     * @return 是否存在
     */
    boolean existsByTemplateCode(String templateCode);

    /**
     * 检查模板编码是否存在（排除指定ID）
     *
     * @param templateCode 模板编码
     * @param excludeId    排除的模板ID
     * @return 是否存在
     */
    boolean existsByTemplateCodeAndIdNot(String templateCode, String excludeId);

    /**
     * 根据版本查询模板
     *
     * @param templateCode 模板编码
     * @param version      版本号
     * @return 模板信息
     */
    Optional<NotificationTemplate> findByTemplateCodeAndVersion(String templateCode, String version);

    /**
     * 查询模板的所有版本
     *
     * @param templateCode 模板编码
     * @param pageable     分页参数
     * @return 模板版本列表
     */
    @Query("SELECT t FROM NotificationTemplate t WHERE t.templateCode = :templateCode ORDER BY t.version DESC")
    Page<NotificationTemplate> findVersionsByTemplateCode(@Param("templateCode") String templateCode, Pageable pageable);

    /**
     * 查询模板的最新版本
     *
     * @param templateCode 模板编码
     * @return 最新版本模板
     */
    @Query("SELECT t FROM NotificationTemplate t WHERE t.templateCode = :templateCode ORDER BY t.version DESC LIMIT 1")
    Optional<NotificationTemplate> findLatestVersionByTemplateCode(@Param("templateCode") String templateCode);

    /**
     * 根据优先级范围查询模板
     *
     * @param minPriority 最小优先级
     * @param maxPriority 最大优先级
     * @param pageable    分页参数
     * @return 模板列表
     */
    @Query("SELECT t FROM NotificationTemplate t WHERE t.priority BETWEEN :minPriority AND :maxPriority ORDER BY t.priority DESC")
    Page<NotificationTemplate> findByPriorityRange(@Param("minPriority") Integer minPriority, @Param("maxPriority") Integer maxPriority, Pageable pageable);

    /**
     * 根据生效时间范围查询模板
     *
     * @param currentTime 当前时间
     * @param pageable    分页参数
     * @return 有效模板列表
     */
    @Query("SELECT t FROM NotificationTemplate t WHERE (t.effectiveTime IS NULL OR t.effectiveTime <= :currentTime) AND (t.expireTime IS NULL OR t.expireTime > :currentTime) AND t.status = 'ACTIVE' ORDER BY t.priority DESC")
    Page<NotificationTemplate> findEffectiveTemplates(@Param("currentTime") LocalDateTime currentTime, Pageable pageable);

    /**
     * 查询支持多渠道的模板
     *
     * @param pageable 分页参数
     * @return 多渠道模板列表
     */
    @Query("SELECT t FROM NotificationTemplate t WHERE LENGTH(t.channels) - LENGTH(REPLACE(t.channels, ',', '')) >= 1 AND t.status = 'ACTIVE' ORDER BY t.createdTime DESC")
    Page<NotificationTemplate> findMultiChannelTemplates(Pageable pageable);

    /**
     * 根据模板名称模糊查询
     *
     * @param templateName 模板名称关键字
     * @param pageable     分页参数
     * @return 模板列表
     */
    @Query("SELECT t FROM NotificationTemplate t WHERE t.templateName LIKE %:templateName% ORDER BY t.createdTime DESC")
    Page<NotificationTemplate> findByTemplateNameContaining(@Param("templateName") String templateName, Pageable pageable);

    /**
     * 根据描述模糊查询
     *
     * @param description 描述关键字
     * @param pageable    分页参数
     * @return 模板列表
     */
    @Query("SELECT t FROM NotificationTemplate t WHERE t.description LIKE %:description% ORDER BY t.createdTime DESC")
    Page<NotificationTemplate> findByDescriptionContaining(@Param("description") String description, Pageable pageable);
}