package com.wmp.notification.repository;

import com.wmp.notification.entity.Notification;
import com.wmp.notification.entity.Notification.NotificationStatus;
import com.wmp.notification.entity.Notification.NotificationType;
import com.wmp.notification.entity.Notification.Priority;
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
 * 通知数据访问层接口
 * 提供通知相关的数据库操作方法
 *
 * @author WMP Team
 * @version 1.0
 * @since 2024-01-01
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, String>, JpaSpecificationExecutor<Notification> {

    /**
     * 根据用户ID查询通知列表
     *
     * @param userId   用户ID
     * @param pageable 分页参数
     * @return 通知分页列表
     */
    Page<Notification> findByUserId(String userId, Pageable pageable);

    /**
     * 根据用户ID和通知状态查询通知列表
     *
     * @param userId 用户ID
     * @param status 通知状态
     * @param pageable 分页参数
     * @return 通知分页列表
     */
    Page<Notification> findByUserIdAndStatus(String userId, NotificationStatus status, Pageable pageable);

    /**
     * 根据用户ID和通知类型查询通知列表
     *
     * @param userId 用户ID
     * @param type   通知类型
     * @param pageable 分页参数
     * @return 通知分页列表
     */
    Page<Notification> findByUserIdAndType(String userId, NotificationType type, Pageable pageable);

    /**
     * 根据用户ID查询未读通知列表
     *
     * @param userId 用户ID
     * @param pageable 分页参数
     * @return 未读通知分页列表
     */
    @Query("SELECT n FROM Notification n WHERE n.userId = :userId AND n.readTime IS NULL ORDER BY n.createdTime DESC")
    Page<Notification> findUnreadByUserId(@Param("userId") String userId, Pageable pageable);

    /**
     * 统计用户未读通知数量
     *
     * @param userId 用户ID
     * @return 未读通知数量
     */
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.userId = :userId AND n.readTime IS NULL")
    long countUnreadByUserId(@Param("userId") String userId);

    /**
     * 根据用户ID和优先级查询通知列表
     *
     * @param userId   用户ID
     * @param priority 优先级
     * @param pageable 分页参数
     * @return 通知分页列表
     */
    Page<Notification> findByUserIdAndPriority(String userId, Priority priority, Pageable pageable);

    /**
     * 查询高优先级未读通知
     *
     * @param userId 用户ID
     * @param pageable 分页参数
     * @return 高优先级未读通知列表
     */
    @Query("SELECT n FROM Notification n WHERE n.userId = :userId AND n.priority = 'HIGH' AND n.readTime IS NULL ORDER BY n.createdTime DESC")
    Page<Notification> findHighPriorityUnreadByUserId(@Param("userId") String userId, Pageable pageable);

    /**
     * 查询即将过期的通知
     *
     * @param userId     用户ID
     * @param expireTime 过期时间阈值
     * @param pageable   分页参数
     * @return 即将过期的通知列表
     */
    @Query("SELECT n FROM Notification n WHERE n.userId = :userId AND n.expireTime IS NOT NULL AND n.expireTime <= :expireTime AND n.status != 'EXPIRED' ORDER BY n.expireTime ASC")
    Page<Notification> findExpiringByUserId(@Param("userId") String userId, @Param("expireTime") LocalDateTime expireTime, Pageable pageable);

    /**
     * 查询发送失败的通知
     *
     * @param pageable 分页参数
     * @return 发送失败的通知列表
     */
    @Query("SELECT n FROM Notification n WHERE n.status = 'FAILED' ORDER BY n.createdTime DESC")
    Page<Notification> findFailedNotifications(Pageable pageable);

    /**
     * 查询需要重试的通知
     *
     * @param currentTime 当前时间
     * @param pageable    分页参数
     * @return 需要重试的通知列表
     */
    @Query("SELECT n FROM Notification n WHERE n.status = 'FAILED' AND n.retryCount < n.maxRetryCount AND (n.nextRetryTime IS NULL OR n.nextRetryTime <= :currentTime) ORDER BY n.nextRetryTime ASC")
    Page<Notification> findNotificationsForRetry(@Param("currentTime") LocalDateTime currentTime, Pageable pageable);

    /**
     * 查询定时发送的通知
     *
     * @param currentTime 当前时间
     * @param pageable    分页参数
     * @return 定时发送的通知列表
     */
    @Query("SELECT n FROM Notification n WHERE n.status = 'PENDING' AND n.scheduledTime IS NOT NULL AND n.scheduledTime <= :currentTime ORDER BY n.scheduledTime ASC")
    Page<Notification> findScheduledNotifications(@Param("currentTime") LocalDateTime currentTime, Pageable pageable);

    /**
     * 根据关联账户ID查询通知
     *
     * @param accountId 账户ID
     * @param pageable  分页参数
     * @return 通知列表
     */
    Page<Notification> findByRelatedAccountId(String accountId, Pageable pageable);

    /**
     * 根据关联风险评估ID查询通知
     *
     * @param riskAssessmentId 风险评估ID
     * @param pageable         分页参数
     * @return 通知列表
     */
    Page<Notification> findByRelatedRiskAssessmentId(String riskAssessmentId, Pageable pageable);

    /**
     * 根据关联风险监控ID查询通知
     *
     * @param riskMonitorId 风险监控ID
     * @param pageable      分页参数
     * @return 通知列表
     */
    Page<Notification> findByRelatedRiskMonitorId(String riskMonitorId, Pageable pageable);

    /**
     * 批量标记通知为已读
     *
     * @param userId   用户ID
     * @param readTime 阅读时间
     * @return 更新的记录数
     */
    @Modifying
    @Query("UPDATE Notification n SET n.readTime = :readTime WHERE n.userId = :userId AND n.readTime IS NULL")
    int markAllAsReadByUserId(@Param("userId") String userId, @Param("readTime") LocalDateTime readTime);

    /**
     * 批量标记指定通知为已读
     *
     * @param notificationIds 通知ID列表
     * @param readTime        阅读时间
     * @return 更新的记录数
     */
    @Modifying
    @Query("UPDATE Notification n SET n.readTime = :readTime WHERE n.id IN :notificationIds AND n.readTime IS NULL")
    int markAsReadByIds(@Param("notificationIds") List<String> notificationIds, @Param("readTime") LocalDateTime readTime);

    /**
     * 更新通知状态
     *
     * @param notificationId 通知ID
     * @param status         新状态
     * @param updateTime     更新时间
     * @return 更新的记录数
     */
    @Modifying
    @Query("UPDATE Notification n SET n.status = :status, n.updatedTime = :updateTime WHERE n.id = :notificationId")
    int updateStatus(@Param("notificationId") String notificationId, @Param("status") NotificationStatus status, @Param("updateTime") LocalDateTime updateTime);

    /**
     * 更新通知发送时间
     *
     * @param notificationId 通知ID
     * @param sentTime       发送时间
     * @return 更新的记录数
     */
    @Modifying
    @Query("UPDATE Notification n SET n.sentTime = :sentTime WHERE n.id = :notificationId")
    int updateSentTime(@Param("notificationId") String notificationId, @Param("sentTime") LocalDateTime sentTime);

    /**
     * 增加重试次数
     *
     * @param notificationId  通知ID
     * @param nextRetryTime   下次重试时间
     * @param errorMessage    错误信息
     * @return 更新的记录数
     */
    @Modifying
    @Query("UPDATE Notification n SET n.retryCount = n.retryCount + 1, n.nextRetryTime = :nextRetryTime, n.errorMessage = :errorMessage WHERE n.id = :notificationId")
    int incrementRetryCount(@Param("notificationId") String notificationId, @Param("nextRetryTime") LocalDateTime nextRetryTime, @Param("errorMessage") String errorMessage);

    /**
     * 清理过期通知
     *
     * @param expireTime 过期时间阈值
     * @return 删除的记录数
     */
    @Modifying
    @Query("DELETE FROM Notification n WHERE n.expireTime IS NOT NULL AND n.expireTime < :expireTime")
    int deleteExpiredNotifications(@Param("expireTime") LocalDateTime expireTime);

    /**
     * 清理已发送的历史通知
     *
     * @param beforeTime 时间阈值
     * @return 删除的记录数
     */
    @Modifying
    @Query("DELETE FROM Notification n WHERE n.status = 'SENT' AND n.sentTime < :beforeTime")
    int deleteOldSentNotifications(@Param("beforeTime") LocalDateTime beforeTime);

    /**
     * 统计用户今日发送的通知数量
     *
     * @param userId    用户ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 发送数量
     */
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.userId = :userId AND n.sentTime BETWEEN :startTime AND :endTime")
    long countSentNotificationsByUserIdAndTimeRange(@Param("userId") String userId, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 统计系统今日发送的通知数量
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 发送数量
     */
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.sentTime BETWEEN :startTime AND :endTime")
    long countSentNotificationsByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 统计通知发送成功率
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 成功率统计结果 [总数, 成功数]
     */
    @Query("SELECT COUNT(n), SUM(CASE WHEN n.status = 'SENT' THEN 1 ELSE 0 END) FROM Notification n WHERE n.createdTime BETWEEN :startTime AND :endTime")
    Object[] getSuccessRateStatistics(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 根据模板ID查询通知
     *
     * @param templateId 模板ID
     * @param pageable   分页参数
     * @return 通知列表
     */
    Page<Notification> findByTemplateId(String templateId, Pageable pageable);

    /**
     * 根据来源系统查询通知
     *
     * @param sourceSystem 来源系统
     * @param pageable     分页参数
     * @return 通知列表
     */
    Page<Notification> findBySourceSystem(String sourceSystem, Pageable pageable);

    /**
     * 根据分类查询通知
     *
     * @param category 分类
     * @param pageable 分页参数
     * @return 通知列表
     */
    Page<Notification> findByCategory(String category, Pageable pageable);

    /**
     * 根据标签查询通知
     *
     * @param tag      标签
     * @param pageable 分页参数
     * @return 通知列表
     */
    @Query("SELECT n FROM Notification n WHERE n.tags LIKE %:tag% ORDER BY n.createdTime DESC")
    Page<Notification> findByTag(@Param("tag") String tag, Pageable pageable);

    /**
     * 查询用户最近的通知
     *
     * @param userId 用户ID
     * @param limit  限制数量
     * @return 最近通知列表
     */
    @Query(value = "SELECT * FROM notification WHERE user_id = :userId ORDER BY created_time DESC LIMIT :limit", nativeQuery = true)
    List<Notification> findRecentNotificationsByUserId(@Param("userId") String userId, @Param("limit") int limit);

    /**
     * 查询系统最近的通知
     *
     * @param limit 限制数量
     * @return 最近通知列表
     */
    @Query(value = "SELECT * FROM notification ORDER BY created_time DESC LIMIT :limit", nativeQuery = true)
    List<Notification> findRecentNotifications(@Param("limit") int limit);

    /**
     * 检查通知是否存在
     *
     * @param notificationId 通知ID
     * @return 是否存在
     */
    boolean existsById(String notificationId);

    /**
     * 根据用户ID和时间范围查询通知
     *
     * @param userId    用户ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param pageable  分页参数
     * @return 通知列表
     */
    @Query("SELECT n FROM Notification n WHERE n.userId = :userId AND n.createdTime BETWEEN :startTime AND :endTime ORDER BY n.createdTime DESC")
    Page<Notification> findByUserIdAndTimeRange(@Param("userId") String userId, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime, Pageable pageable);

    /**
     * 根据多个状态查询通知
     *
     * @param statuses 状态列表
     * @param pageable 分页参数
     * @return 通知列表
     */
    Page<Notification> findByStatusIn(List<NotificationStatus> statuses, Pageable pageable);

    /**
     * 根据用户ID和多个状态查询通知
     *
     * @param userId   用户ID
     * @param statuses 状态列表
     * @param pageable 分页参数
     * @return 通知列表
     */
    Page<Notification> findByUserIdAndStatusIn(String userId, List<NotificationStatus> statuses, Pageable pageable);
}