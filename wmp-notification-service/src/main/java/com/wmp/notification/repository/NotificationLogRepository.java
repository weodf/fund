package com.wmp.notification.repository;

import com.wmp.notification.entity.NotificationLog;
import com.wmp.notification.entity.NotificationLog.OperationType;
import com.wmp.notification.entity.NotificationLog.OperationStatus;
import com.wmp.notification.entity.Notification.NotificationChannel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 通知日志数据访问层接口
 * 提供通知日志相关的数据库操作方法
 *
 * @author WMP Team
 * @version 1.0
 * @since 2024-01-01
 */
@Repository
public interface NotificationLogRepository extends JpaRepository<NotificationLog, String>, JpaSpecificationExecutor<NotificationLog> {

    /**
     * 根据通知ID查询日志列表
     *
     * @param notificationId 通知ID
     * @param pageable       分页参数
     * @return 日志分页列表
     */
    Page<NotificationLog> findByNotificationId(String notificationId, Pageable pageable);

    /**
     * 根据用户ID查询日志列表
     *
     * @param userId   用户ID
     * @param pageable 分页参数
     * @return 日志分页列表
     */
    Page<NotificationLog> findByUserId(String userId, Pageable pageable);

    /**
     * 根据操作类型查询日志列表
     *
     * @param operationType 操作类型
     * @param pageable      分页参数
     * @return 日志分页列表
     */
    Page<NotificationLog> findByOperationType(OperationType operationType, Pageable pageable);

    /**
     * 根据操作状态查询日志列表
     *
     * @param operationStatus 操作状态
     * @param pageable        分页参数
     * @return 日志分页列表
     */
    Page<NotificationLog> findByOperationStatus(OperationStatus operationStatus, Pageable pageable);

    /**
     * 根据通知渠道查询日志列表
     *
     * @param channel  通知渠道
     * @param pageable 分页参数
     * @return 日志分页列表
     */
    Page<NotificationLog> findByChannel(NotificationChannel channel, Pageable pageable);

    /**
     * 根据通知ID和操作类型查询日志列表
     *
     * @param notificationId 通知ID
     * @param operationType  操作类型
     * @param pageable       分页参数
     * @return 日志分页列表
     */
    Page<NotificationLog> findByNotificationIdAndOperationType(String notificationId, OperationType operationType, Pageable pageable);

    /**
     * 根据用户ID和操作类型查询日志列表
     *
     * @param userId        用户ID
     * @param operationType 操作类型
     * @param pageable      分页参数
     * @return 日志分页列表
     */
    Page<NotificationLog> findByUserIdAndOperationType(String userId, OperationType operationType, Pageable pageable);

    /**
     * 查询失败的操作日志
     *
     * @param pageable 分页参数
     * @return 失败日志分页列表
     */
    @Query("SELECT l FROM NotificationLog l WHERE l.operationStatus = 'FAILED' ORDER BY l.operationTime DESC")
    Page<NotificationLog> findFailedOperations(Pageable pageable);

    /**
     * 查询处理时间超过阈值的日志
     *
     * @param thresholdMs 处理时间阈值（毫秒）
     * @param pageable    分页参数
     * @return 超时日志分页列表
     */
    @Query("SELECT l FROM NotificationLog l WHERE l.processingTimeMs > :thresholdMs ORDER BY l.processingTimeMs DESC")
    Page<NotificationLog> findSlowOperations(@Param("thresholdMs") Long thresholdMs, Pageable pageable);

    /**
     * 根据时间范围查询日志
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param pageable  分页参数
     * @return 日志分页列表
     */
    @Query("SELECT l FROM NotificationLog l WHERE l.operationTime BETWEEN :startTime AND :endTime ORDER BY l.operationTime DESC")
    Page<NotificationLog> findByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime, Pageable pageable);

    /**
     * 根据操作员查询日志
     *
     * @param operator 操作员
     * @param pageable 分页参数
     * @return 日志分页列表
     */
    Page<NotificationLog> findByOperator(String operator, Pageable pageable);

    /**
     * 根据操作来源查询日志
     *
     * @param operationSource 操作来源
     * @param pageable        分页参数
     * @return 日志分页列表
     */
    Page<NotificationLog> findByOperationSource(String operationSource, Pageable pageable);

    /**
     * 根据会话ID查询日志
     *
     * @param sessionId 会话ID
     * @param pageable  分页参数
     * @return 日志分页列表
     */
    Page<NotificationLog> findBySessionId(String sessionId, Pageable pageable);

    /**
     * 根据跟踪ID查询日志
     *
     * @param traceId  跟踪ID
     * @param pageable 分页参数
     * @return 日志分页列表
     */
    Page<NotificationLog> findByTraceId(String traceId, Pageable pageable);

    /**
     * 查询重试操作日志
     *
     * @param pageable 分页参数
     * @return 重试日志分页列表
     */
    @Query("SELECT l FROM NotificationLog l WHERE l.retryCount > 0 ORDER BY l.operationTime DESC")
    Page<NotificationLog> findRetryOperations(Pageable pageable);

    /**
     * 查询有错误信息的日志
     *
     * @param pageable 分页参数
     * @return 错误日志分页列表
     */
    @Query("SELECT l FROM NotificationLog l WHERE l.errorMessage IS NOT NULL AND l.errorMessage != '' ORDER BY l.operationTime DESC")
    Page<NotificationLog> findLogsWithErrors(Pageable pageable);

    /**
     * 查询发送操作日志
     *
     * @param pageable 分页参数
     * @return 发送日志分页列表
     */
    @Query("SELECT l FROM NotificationLog l WHERE l.operationType IN ('SEND', 'BATCH_SEND', 'SCHEDULED_SEND') ORDER BY l.operationTime DESC")
    Page<NotificationLog> findSendOperations(Pageable pageable);

    /**
     * 查询用户交互操作日志
     *
     * @param pageable 分页参数
     * @return 用户交互日志分页列表
     */
    @Query("SELECT l FROM NotificationLog l WHERE l.operationType IN ('READ', 'CONFIRM', 'ACTION_TAKEN') ORDER BY l.operationTime DESC")
    Page<NotificationLog> findUserInteractionOperations(Pageable pageable);

    /**
     * 查询系统操作日志
     *
     * @param pageable 分页参数
     * @return 系统操作日志分页列表
     */
    @Query("SELECT l FROM NotificationLog l WHERE l.operationType IN ('CREATE', 'UPDATE', 'DELETE', 'STATUS_CHANGE') ORDER BY l.operationTime DESC")
    Page<NotificationLog> findSystemOperations(Pageable pageable);

    /**
     * 统计操作成功率
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 成功率统计结果 [总数, 成功数]
     */
    @Query("SELECT COUNT(l), SUM(CASE WHEN l.operationStatus = 'SUCCESS' THEN 1 ELSE 0 END) FROM NotificationLog l WHERE l.operationTime BETWEEN :startTime AND :endTime")
    Object[] getSuccessRateStatistics(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 统计各操作类型的数量
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 操作类型统计结果
     */
    @Query("SELECT l.operationType, COUNT(l) FROM NotificationLog l WHERE l.operationTime BETWEEN :startTime AND :endTime GROUP BY l.operationType")
    List<Object[]> getOperationTypeStatistics(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 统计各渠道的操作数量
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 渠道统计结果
     */
    @Query("SELECT l.channel, COUNT(l) FROM NotificationLog l WHERE l.operationTime BETWEEN :startTime AND :endTime AND l.channel IS NOT NULL GROUP BY l.channel")
    List<Object[]> getChannelStatistics(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 统计平均处理时间
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 平均处理时间（毫秒）
     */
    @Query("SELECT AVG(l.processingTimeMs) FROM NotificationLog l WHERE l.operationTime BETWEEN :startTime AND :endTime AND l.processingTimeMs IS NOT NULL")
    Double getAverageProcessingTime(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 统计最大处理时间
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 最大处理时间（毫秒）
     */
    @Query("SELECT MAX(l.processingTimeMs) FROM NotificationLog l WHERE l.operationTime BETWEEN :startTime AND :endTime AND l.processingTimeMs IS NOT NULL")
    Long getMaxProcessingTime(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 统计错误操作数量
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 错误操作数量
     */
    @Query("SELECT COUNT(l) FROM NotificationLog l WHERE l.operationTime BETWEEN :startTime AND :endTime AND l.operationStatus = 'FAILED'")
    long countFailedOperations(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 统计重试操作数量
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 重试操作数量
     */
    @Query("SELECT COUNT(l) FROM NotificationLog l WHERE l.operationTime BETWEEN :startTime AND :endTime AND l.retryCount > 0")
    long countRetryOperations(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 根据通知ID统计操作数量
     *
     * @param notificationId 通知ID
     * @return 操作数量
     */
    long countByNotificationId(String notificationId);

    /**
     * 根据用户ID统计操作数量
     *
     * @param userId    用户ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 操作数量
     */
    @Query("SELECT COUNT(l) FROM NotificationLog l WHERE l.userId = :userId AND l.operationTime BETWEEN :startTime AND :endTime")
    long countByUserIdAndTimeRange(@Param("userId") String userId, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 查询最近的日志记录
     *
     * @param limit 限制数量
     * @return 最近日志列表
     */
    @Query(value = "SELECT * FROM notification_log ORDER BY operation_time DESC LIMIT :limit", nativeQuery = true)
    List<NotificationLog> findRecentLogs(@Param("limit") int limit);

    /**
     * 根据通知ID查询最近的日志记录
     *
     * @param notificationId 通知ID
     * @param limit          限制数量
     * @return 最近日志列表
     */
    @Query(value = "SELECT * FROM notification_log WHERE notification_id = :notificationId ORDER BY operation_time DESC LIMIT :limit", nativeQuery = true)
    List<NotificationLog> findRecentLogsByNotificationId(@Param("notificationId") String notificationId, @Param("limit") int limit);

    /**
     * 根据用户ID查询最近的日志记录
     *
     * @param userId 用户ID
     * @param limit  限制数量
     * @return 最近日志列表
     */
    @Query(value = "SELECT * FROM notification_log WHERE user_id = :userId ORDER BY operation_time DESC LIMIT :limit", nativeQuery = true)
    List<NotificationLog> findRecentLogsByUserId(@Param("userId") String userId, @Param("limit") int limit);

    /**
     * 清理旧的日志记录
     *
     * @param beforeTime 时间阈值
     * @return 删除的记录数
     */
    @Query("DELETE FROM NotificationLog l WHERE l.operationTime < :beforeTime")
    int deleteOldLogs(@Param("beforeTime") LocalDateTime beforeTime);

    /**
     * 根据多个操作状态查询日志
     *
     * @param statuses 状态列表
     * @param pageable 分页参数
     * @return 日志列表
     */
    Page<NotificationLog> findByOperationStatusIn(List<OperationStatus> statuses, Pageable pageable);

    /**
     * 根据多个操作类型查询日志
     *
     * @param operationTypes 操作类型列表
     * @param pageable       分页参数
     * @return 日志列表
     */
    Page<NotificationLog> findByOperationTypeIn(List<OperationType> operationTypes, Pageable pageable);

    /**
     * 根据通知ID和时间范围查询日志
     *
     * @param notificationId 通知ID
     * @param startTime      开始时间
     * @param endTime        结束时间
     * @param pageable       分页参数
     * @return 日志列表
     */
    @Query("SELECT l FROM NotificationLog l WHERE l.notificationId = :notificationId AND l.operationTime BETWEEN :startTime AND :endTime ORDER BY l.operationTime DESC")
    Page<NotificationLog> findByNotificationIdAndTimeRange(@Param("notificationId") String notificationId, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime, Pageable pageable);

    /**
     * 根据用户ID和时间范围查询日志
     *
     * @param userId    用户ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param pageable  分页参数
     * @return 日志列表
     */
    @Query("SELECT l FROM NotificationLog l WHERE l.userId = :userId AND l.operationTime BETWEEN :startTime AND :endTime ORDER BY l.operationTime DESC")
    Page<NotificationLog> findByUserIdAndTimeRange(@Param("userId") String userId, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime, Pageable pageable);

    /**
     * 查询关键操作日志
     *
     * @param pageable 分页参数
     * @return 关键操作日志列表
     */
    @Query("SELECT l FROM NotificationLog l WHERE l.operationType IN ('CREATE', 'DELETE', 'STATUS_CHANGE', 'SEND') OR l.operationStatus = 'FAILED' ORDER BY l.operationTime DESC")
    Page<NotificationLog> findCriticalOperations(Pageable pageable);

    /**
     * 查询需要告警的日志
     *
     * @param pageable 分页参数
     * @return 需要告警的日志列表
     */
    @Query("SELECT l FROM NotificationLog l WHERE l.operationStatus = 'FAILED' OR l.processingTimeMs > 5000 ORDER BY l.operationTime DESC")
    Page<NotificationLog> findLogsRequiringAlert(Pageable pageable);

    /**
     * 根据外部系统响应查询日志
     *
     * @param hasExternalResponse 是否有外部系统响应
     * @param pageable            分页参数
     * @return 日志列表
     */
    @Query("SELECT l FROM NotificationLog l WHERE (:hasExternalResponse = true AND l.externalSystemResponse IS NOT NULL) OR (:hasExternalResponse = false AND l.externalSystemResponse IS NULL) ORDER BY l.operationTime DESC")
    Page<NotificationLog> findByExternalResponseExists(@Param("hasExternalResponse") boolean hasExternalResponse, Pageable pageable);

    /**
     * 根据投递回执查询日志
     *
     * @param hasDeliveryReceipt 是否有投递回执
     * @param pageable           分页参数
     * @return 日志列表
     */
    @Query("SELECT l FROM NotificationLog l WHERE (:hasDeliveryReceipt = true AND l.deliveryReceipt IS NOT NULL) OR (:hasDeliveryReceipt = false AND l.deliveryReceipt IS NULL) ORDER BY l.operationTime DESC")
    Page<NotificationLog> findByDeliveryReceiptExists(@Param("hasDeliveryReceipt") boolean hasDeliveryReceipt, Pageable pageable);
}