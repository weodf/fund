package com.citi.wmp.notification.service;

import com.citi.wmp.notification.entity.Notification;
import com.citi.wmp.notification.entity.NotificationTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 通知服务接口
 *
 * @author Wealth Management Platform Team
 */
public interface NotificationService {

    // ==================== 通知基础操作 ====================

    /**
     * 创建通知
     *
     * @param notification 通知对象
     * @return 创建的通知
     */
    Notification createNotification(Notification notification);

    /**
     * 批量创建通知
     *
     * @param notifications 通知列表
     * @return 创建的通知列表
     */
    List<Notification> createNotifications(List<Notification> notifications);

    /**
     * 根据ID查询通知
     *
     * @param id 通知ID
     * @return 通知对象
     */
    Optional<Notification> findById(Long id);

    /**
     * 根据用户ID查询通知
     *
     * @param userId 用户ID
     * @param pageable 分页参数
     * @return 通知分页列表
     */
    Page<Notification> findByUserId(Long userId, Pageable pageable);

    /**
     * 根据用户ID和状态查询通知
     *
     * @param userId 用户ID
     * @param status 通知状态
     * @param pageable 分页参数
     * @return 通知分页列表
     */
    Page<Notification> findByUserIdAndStatus(Long userId, Notification.NotificationStatus status, Pageable pageable);

    /**
     * 根据通知类型查询通知
     *
     * @param notificationType 通知类型
     * @param pageable 分页参数
     * @return 通知分页列表
     */
    Page<Notification> findByNotificationType(Notification.NotificationType notificationType, Pageable pageable);

    /**
     * 更新通知
     *
     * @param notification 通知对象
     * @return 更新后的通知
     */
    Notification updateNotification(Notification notification);

    /**
     * 删除通知
     *
     * @param id 通知ID
     */
    void deleteNotification(Long id);

    /**
     * 批量删除通知
     *
     * @param ids 通知ID列表
     */
    void deleteNotifications(List<Long> ids);

    // ==================== 通知发送操作 ====================

    /**
     * 发送通知
     *
     * @param notificationId 通知ID
     * @return 发送结果
     */
    boolean sendNotification(Long notificationId);

    /**
     * 立即发送通知
     *
     * @param notification 通知对象
     * @return 发送结果
     */
    boolean sendNotificationImmediately(Notification notification);

    /**
     * 批量发送通知
     *
     * @param notificationIds 通知ID列表
     * @return 发送结果统计
     */
    Map<String, Integer> batchSendNotifications(List<Long> notificationIds);

    /**
     * 定时发送通知
     *
     * @param notificationId 通知ID
     * @param scheduledTime 计划发送时间
     * @return 调度结果
     */
    boolean scheduleNotification(Long notificationId, LocalDateTime scheduledTime);

    /**
     * 重试发送失败的通知
     *
     * @param notificationId 通知ID
     * @return 重试结果
     */
    boolean retryNotification(Long notificationId);

    /**
     * 取消通知发送
     *
     * @param notificationId 通知ID
     * @return 取消结果
     */
    boolean cancelNotification(Long notificationId);

    // ==================== 通知状态管理 ====================

    /**
     * 更新通知状态
     *
     * @param notificationId 通知ID
     * @param status 新状态
     * @return 更新结果
     */
    boolean updateNotificationStatus(Long notificationId, Notification.NotificationStatus status);

    /**
     * 标记通知为已读
     *
     * @param notificationId 通知ID
     * @param userId 用户ID
     * @return 标记结果
     */
    boolean markAsRead(Long notificationId, Long userId);

    /**
     * 确认通知
     *
     * @param notificationId 通知ID
     * @param userId 用户ID
     * @return 确认结果
     */
    boolean acknowledgeNotification(Long notificationId, Long userId);

    /**
     * 批量标记为已读
     *
     * @param notificationIds 通知ID列表
     * @param userId 用户ID
     * @return 标记结果统计
     */
    Map<String, Integer> batchMarkAsRead(List<Long> notificationIds, Long userId);

    /**
     * 标记用户所有通知为已读
     *
     * @param userId 用户ID
     * @return 标记数量
     */
    int markAllAsReadForUser(Long userId);

    // ==================== 通知查询和统计 ====================

    /**
     * 查询用户未读通知数量
     *
     * @param userId 用户ID
     * @return 未读通知数量
     */
    long getUnreadCount(Long userId);

    /**
     * 查询用户未读通知
     *
     * @param userId 用户ID
     * @param limit 限制数量
     * @return 未读通知列表
     */
    List<Notification> getUnreadNotifications(Long userId, int limit);

    /**
     * 查询高优先级通知
     *
     * @param userId 用户ID
     * @param pageable 分页参数
     * @return 高优先级通知分页列表
     */
    Page<Notification> getHighPriorityNotifications(Long userId, Pageable pageable);

    /**
     * 查询即将过期的通知
     *
     * @param hours 小时数
     * @return 即将过期的通知列表
     */
    List<Notification> getExpiringNotifications(int hours);

    /**
     * 查询失败的通知
     *
     * @param pageable 分页参数
     * @return 失败通知分页列表
     */
    Page<Notification> getFailedNotifications(Pageable pageable);

    /**
     * 查询需要重试的通知
     *
     * @return 需要重试的通知列表
     */
    List<Notification> getNotificationsForRetry();

    /**
     * 获取通知统计信息
     *
     * @param userId 用户ID（可选）
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 统计信息
     */
    Map<String, Object> getNotificationStatistics(Long userId, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * 获取通知发送成功率
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 成功率
     */
    double getNotificationSuccessRate(LocalDateTime startDate, LocalDateTime endDate);

    // ==================== 模板相关操作 ====================

    /**
     * 使用模板创建通知
     *
     * @param templateCode 模板编码
     * @param userId 用户ID
     * @param variables 模板变量
     * @param channels 通知渠道
     * @return 创建的通知
     */
    Notification createNotificationFromTemplate(String templateCode, Long userId, 
                                               Map<String, Object> variables, 
                                               List<Notification.NotificationChannel> channels);

    /**
     * 渲染通知模板
     *
     * @param template 通知模板
     * @param variables 模板变量
     * @return 渲染结果
     */
    Map<String, String> renderTemplate(NotificationTemplate template, Map<String, Object> variables);

    /**
     * 验证模板变量
     *
     * @param templateCode 模板编码
     * @param variables 模板变量
     * @return 验证结果
     */
    boolean validateTemplateVariables(String templateCode, Map<String, Object> variables);

    // ==================== 渠道管理 ====================

    /**
     * 检查渠道可用性
     *
     * @param channel 通知渠道
     * @return 可用性状态
     */
    boolean isChannelAvailable(Notification.NotificationChannel channel);

    /**
     * 获取用户首选渠道
     *
     * @param userId 用户ID
     * @return 首选渠道列表
     */
    List<Notification.NotificationChannel> getUserPreferredChannels(Long userId);

    /**
     * 设置用户首选渠道
     *
     * @param userId 用户ID
     * @param channels 首选渠道列表
     * @return 设置结果
     */
    boolean setUserPreferredChannels(Long userId, List<Notification.NotificationChannel> channels);

    /**
     * 切换通知渠道
     *
     * @param notificationId 通知ID
     * @param newChannels 新渠道列表
     * @return 切换结果
     */
    boolean switchNotificationChannels(Long notificationId, List<Notification.NotificationChannel> newChannels);

    // ==================== 限流和控制 ====================

    /**
     * 检查用户发送限制
     *
     * @param userId 用户ID
     * @param channel 通知渠道
     * @return 是否允许发送
     */
    boolean checkUserSendLimit(Long userId, Notification.NotificationChannel channel);

    /**
     * 获取用户今日发送统计
     *
     * @param userId 用户ID
     * @return 发送统计
     */
    Map<String, Integer> getUserTodaySendStats(Long userId);

    /**
     * 检查系统发送限制
     *
     * @param channel 通知渠道
     * @return 是否允许发送
     */
    boolean checkSystemSendLimit(Notification.NotificationChannel channel);

    // ==================== 数据清理和维护 ====================

    /**
     * 清理过期通知
     *
     * @param days 保留天数
     * @return 清理数量
     */
    int cleanupExpiredNotifications(int days);

    /**
     * 归档历史通知
     *
     * @param days 归档天数
     * @return 归档数量
     */
    int archiveHistoricalNotifications(int days);

    /**
     * 清理失败的通知
     *
     * @param days 保留天数
     * @return 清理数量
     */
    int cleanupFailedNotifications(int days);

    /**
     * 重置通知重试计数
     *
     * @param notificationId 通知ID
     * @return 重置结果
     */
    boolean resetRetryCount(Long notificationId);

    // ==================== 监控和告警 ====================

    /**
     * 获取系统健康状态
     *
     * @return 健康状态信息
     */
    Map<String, Object> getSystemHealthStatus();

    /**
     * 获取渠道状态
     *
     * @return 各渠道状态
     */
    Map<String, Object> getChannelStatus();

    /**
     * 检查是否需要告警
     *
     * @return 告警信息
     */
    List<String> checkAlerts();

    /**
     * 获取性能指标
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 性能指标
     */
    Map<String, Object> getPerformanceMetrics(LocalDateTime startDate, LocalDateTime endDate);

    // ==================== 高级功能 ====================

    /**
     * 智能推荐通知渠道
     *
     * @param userId 用户ID
     * @param notificationType 通知类型
     * @param priority 优先级
     * @return 推荐渠道列表
     */
    List<Notification.NotificationChannel> recommendChannels(Long userId, 
                                                            Notification.NotificationType notificationType, 
                                                            Notification.Priority priority);

    /**
     * 预测最佳发送时间
     *
     * @param userId 用户ID
     * @param notificationType 通知类型
     * @return 最佳发送时间
     */
    LocalDateTime predictOptimalSendTime(Long userId, Notification.NotificationType notificationType);

    /**
     * 个性化通知内容
     *
     * @param notification 通知对象
     * @param userProfile 用户画像
     * @return 个性化后的通知
     */
    Notification personalizeNotification(Notification notification, Map<String, Object> userProfile);

    /**
     * 分析用户通知偏好
     *
     * @param userId 用户ID
     * @return 偏好分析结果
     */
    Map<String, Object> analyzeUserPreferences(Long userId);

    /**
     * 优化通知发送策略
     *
     * @param userId 用户ID
     * @return 优化建议
     */
    Map<String, Object> optimizeSendStrategy(Long userId);
}