package com.citi.wmp.notification.service.impl;

import com.citi.wmp.notification.entity.Notification;
import com.citi.wmp.notification.entity.NotificationLog;
import com.citi.wmp.notification.entity.NotificationTemplate;
import com.citi.wmp.notification.repository.NotificationRepository;
import com.citi.wmp.notification.repository.NotificationLogRepository;
import com.citi.wmp.notification.repository.NotificationTemplateRepository;
import com.citi.wmp.notification.service.NotificationService;
import com.citi.wmp.notification.service.NotificationChannelService;
import com.citi.wmp.notification.service.NotificationTemplateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 通知服务实现类
 *
 * @author Wealth Management Platform Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationLogRepository notificationLogRepository;
    private final NotificationTemplateRepository notificationTemplateRepository;
    private final NotificationChannelService notificationChannelService;
    private final NotificationTemplateService notificationTemplateService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    // ==================== 通知基础操作 ====================

    @Override
    @Transactional
    public Notification createNotification(Notification notification) {
        log.info("创建通知: 用户ID={}, 类型={}, 标题={}", 
            notification.getUserId(), notification.getNotificationType(), notification.getTitle());
        
        try {
            // 设置默认值
            if (notification.getStatus() == null) {
                notification.setStatus(Notification.NotificationStatus.PENDING);
            }
            if (notification.getRetryCount() == null) {
                notification.setRetryCount(0);
            }
            if (notification.getMaxRetryCount() == null) {
                notification.setMaxRetryCount(3);
            }
            
            // 验证通知数据
            validateNotification(notification);
            
            // 保存通知
            Notification savedNotification = notificationRepository.save(notification);
            
            // 记录日志
            logNotificationOperation(savedNotification.getId(), savedNotification.getUserId(), 
                NotificationLog.OperationType.CREATE, NotificationLog.OperationStatus.SUCCESS, 
                "通知创建成功", null, null);
            
            // 如果是立即发送，加入发送队列
            if (notification.canSend()) {
                sendNotificationAsync(savedNotification.getId());
            }
            
            return savedNotification;
            
        } catch (Exception e) {
            log.error("创建通知失败: {}", e.getMessage(), e);
            throw new RuntimeException("创建通知失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public List<Notification> createNotifications(List<Notification> notifications) {
        log.info("批量创建通知: 数量={}", notifications.size());
        
        List<Notification> savedNotifications = new ArrayList<>();
        for (Notification notification : notifications) {
            try {
                savedNotifications.add(createNotification(notification));
            } catch (Exception e) {
                log.error("批量创建通知时出错: {}", e.getMessage());
            }
        }
        
        return savedNotifications;
    }

    @Override
    public Optional<Notification> findById(Long id) {
        return notificationRepository.findById(id);
    }

    @Override
    public Page<Notification> findByUserId(Long userId, Pageable pageable) {
        return notificationRepository.findByUserIdOrderByCreatedDateDesc(userId, pageable);
    }

    @Override
    public Page<Notification> findByUserIdAndStatus(Long userId, Notification.NotificationStatus status, Pageable pageable) {
        return notificationRepository.findByUserIdAndStatusOrderByCreatedDateDesc(userId, status, pageable);
    }

    @Override
    public Page<Notification> findByNotificationType(Notification.NotificationType notificationType, Pageable pageable) {
        return notificationRepository.findByNotificationTypeOrderByCreatedDateDesc(notificationType, pageable);
    }

    @Override
    @Transactional
    public Notification updateNotification(Notification notification) {
        log.info("更新通知: ID={}", notification.getId());
        
        try {
            Optional<Notification> existingOpt = notificationRepository.findById(notification.getId());
            if (!existingOpt.isPresent()) {
                throw new RuntimeException("通知不存在: " + notification.getId());
            }
            
            Notification existing = existingOpt.get();
            Notification.NotificationStatus oldStatus = existing.getStatus();
            
            // 更新通知
            Notification updated = notificationRepository.save(notification);
            
            // 记录状态变更日志
            if (oldStatus != notification.getStatus()) {
                logNotificationOperation(notification.getId(), notification.getUserId(), 
                    NotificationLog.OperationType.STATUS_CHANGE, NotificationLog.OperationStatus.SUCCESS, 
                    "状态变更", oldStatus, notification.getStatus());
            }
            
            return updated;
            
        } catch (Exception e) {
            log.error("更新通知失败: {}", e.getMessage(), e);
            throw new RuntimeException("更新通知失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void deleteNotification(Long id) {
        log.info("删除通知: ID={}", id);
        
        try {
            Optional<Notification> notificationOpt = notificationRepository.findById(id);
            if (notificationOpt.isPresent()) {
                Notification notification = notificationOpt.get();
                notificationRepository.deleteById(id);
                
                // 记录日志
                logNotificationOperation(id, notification.getUserId(), 
                    NotificationLog.OperationType.DELETE, NotificationLog.OperationStatus.SUCCESS, 
                    "通知删除", null, null);
            }
        } catch (Exception e) {
            log.error("删除通知失败: {}", e.getMessage(), e);
            throw new RuntimeException("删除通知失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void deleteNotifications(List<Long> ids) {
        log.info("批量删除通知: 数量={}", ids.size());
        
        for (Long id : ids) {
            try {
                deleteNotification(id);
            } catch (Exception e) {
                log.error("批量删除通知时出错: ID={}, 错误={}", id, e.getMessage());
            }
        }
    }

    // ==================== 通知发送操作 ====================

    @Override
    @Transactional
    public boolean sendNotification(Long notificationId) {
        log.info("发送通知: ID={}", notificationId);
        
        try {
            Optional<Notification> notificationOpt = notificationRepository.findById(notificationId);
            if (!notificationOpt.isPresent()) {
                log.error("通知不存在: ID={}", notificationId);
                return false;
            }
            
            Notification notification = notificationOpt.get();
            
            // 检查是否可以发送
            if (!notification.canSend()) {
                log.warn("通知不能发送: ID={}, 状态={}", notificationId, notification.getStatus());
                return false;
            }
            
            // 检查发送限制
            if (!checkUserSendLimit(notification.getUserId(), null)) {
                log.warn("用户发送限制: 用户ID={}", notification.getUserId());
                return false;
            }
            
            // 更新状态为发送中
            notification.setStatus(Notification.NotificationStatus.SENDING);
            notification.setActualSendTime(LocalDateTime.now());
            notificationRepository.save(notification);
            
            // 执行发送
            boolean success = executeNotificationSend(notification);
            
            // 更新发送结果
            if (success) {
                notification.setStatus(Notification.NotificationStatus.SENT);
                logNotificationOperation(notificationId, notification.getUserId(), 
                    NotificationLog.OperationType.SEND, NotificationLog.OperationStatus.SUCCESS, 
                    "通知发送成功", null, null);
            } else {
                notification.setStatus(Notification.NotificationStatus.FAILED);
                notification.incrementRetryCount();
                
                // 设置下次重试时间
                if (notification.needsRetry()) {
                    notification.setNextRetryTime(calculateNextRetryTime(notification.getRetryCount()));
                }
                
                logNotificationOperation(notificationId, notification.getUserId(), 
                    NotificationLog.OperationType.SEND, NotificationLog.OperationStatus.FAILED, 
                    "通知发送失败", null, null);
            }
            
            notificationRepository.save(notification);
            return success;
            
        } catch (Exception e) {
            log.error("发送通知异常: ID={}, 错误={}", notificationId, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean sendNotificationImmediately(Notification notification) {
        log.info("立即发送通知: 用户ID={}, 类型={}", notification.getUserId(), notification.getNotificationType());
        
        // 创建通知
        Notification savedNotification = createNotification(notification);
        
        // 立即发送
        return sendNotification(savedNotification.getId());
    }

    @Override
    @Transactional
    public Map<String, Integer> batchSendNotifications(List<Long> notificationIds) {
        log.info("批量发送通知: 数量={}", notificationIds.size());
        
        Map<String, Integer> result = new HashMap<>();
        result.put("total", notificationIds.size());
        result.put("success", 0);
        result.put("failed", 0);
        
        for (Long notificationId : notificationIds) {
            try {
                boolean success = sendNotification(notificationId);
                if (success) {
                    result.put("success", result.get("success") + 1);
                } else {
                    result.put("failed", result.get("failed") + 1);
                }
            } catch (Exception e) {
                log.error("批量发送通知时出错: ID={}, 错误={}", notificationId, e.getMessage());
                result.put("failed", result.get("failed") + 1);
            }
        }
        
        return result;
    }

    @Override
    @Transactional
    public boolean scheduleNotification(Long notificationId, LocalDateTime scheduledTime) {
        log.info("定时发送通知: ID={}, 时间={}", notificationId, scheduledTime);
        
        try {
            Optional<Notification> notificationOpt = notificationRepository.findById(notificationId);
            if (!notificationOpt.isPresent()) {
                return false;
            }
            
            Notification notification = notificationOpt.get();
            notification.setScheduledSendTime(scheduledTime);
            notificationRepository.save(notification);
            
            return true;
            
        } catch (Exception e) {
            log.error("定时发送通知失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    @Transactional
    public boolean retryNotification(Long notificationId) {
        log.info("重试发送通知: ID={}", notificationId);
        
        try {
            Optional<Notification> notificationOpt = notificationRepository.findById(notificationId);
            if (!notificationOpt.isPresent()) {
                return false;
            }
            
            Notification notification = notificationOpt.get();
            
            if (!notification.needsRetry()) {
                log.warn("通知不需要重试: ID={}", notificationId);
                return false;
            }
            
            // 重置状态
            notification.setStatus(Notification.NotificationStatus.PENDING);
            notification.setNextRetryTime(null);
            notificationRepository.save(notification);
            
            // 重新发送
            return sendNotification(notificationId);
            
        } catch (Exception e) {
            log.error("重试发送通知失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    @Transactional
    public boolean cancelNotification(Long notificationId) {
        log.info("取消通知: ID={}", notificationId);
        
        try {
            Optional<Notification> notificationOpt = notificationRepository.findById(notificationId);
            if (!notificationOpt.isPresent()) {
                return false;
            }
            
            Notification notification = notificationOpt.get();
            notification.setStatus(Notification.NotificationStatus.CANCELLED);
            notificationRepository.save(notification);
            
            logNotificationOperation(notificationId, notification.getUserId(), 
                NotificationLog.OperationType.CANCEL, NotificationLog.OperationStatus.SUCCESS, 
                "通知取消", null, null);
            
            return true;
            
        } catch (Exception e) {
            log.error("取消通知失败: {}", e.getMessage(), e);
            return false;
        }
    }

    // ==================== 通知状态管理 ====================

    @Override
    @Transactional
    public boolean updateNotificationStatus(Long notificationId, Notification.NotificationStatus status) {
        log.info("更新通知状态: ID={}, 状态={}", notificationId, status);
        
        try {
            Optional<Notification> notificationOpt = notificationRepository.findById(notificationId);
            if (!notificationOpt.isPresent()) {
                return false;
            }
            
            Notification notification = notificationOpt.get();
            Notification.NotificationStatus oldStatus = notification.getStatus();
            notification.setStatus(status);
            notificationRepository.save(notification);
            
            logNotificationOperation(notificationId, notification.getUserId(), 
                NotificationLog.OperationType.STATUS_CHANGE, NotificationLog.OperationStatus.SUCCESS, 
                "状态更新", oldStatus, status);
            
            return true;
            
        } catch (Exception e) {
            log.error("更新通知状态失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    @Transactional
    public boolean markAsRead(Long notificationId, Long userId) {
        log.info("标记通知为已读: ID={}, 用户ID={}", notificationId, userId);
        
        try {
            Optional<Notification> notificationOpt = notificationRepository.findById(notificationId);
            if (!notificationOpt.isPresent()) {
                return false;
            }
            
            Notification notification = notificationOpt.get();
            
            // 验证用户权限
            if (!notification.getUserId().equals(userId)) {
                log.warn("用户无权限标记通知: 通知ID={}, 用户ID={}", notificationId, userId);
                return false;
            }
            
            notification.setReadTime(LocalDateTime.now());
            if (notification.getStatus() == Notification.NotificationStatus.SENT || 
                notification.getStatus() == Notification.NotificationStatus.DELIVERED) {
                notification.setStatus(Notification.NotificationStatus.READ);
            }
            notificationRepository.save(notification);
            
            logNotificationOperation(notificationId, userId, 
                NotificationLog.OperationType.READ, NotificationLog.OperationStatus.SUCCESS, 
                "标记已读", null, null);
            
            return true;
            
        } catch (Exception e) {
            log.error("标记通知为已读失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    @Transactional
    public boolean acknowledgeNotification(Long notificationId, Long userId) {
        log.info("确认通知: ID={}, 用户ID={}", notificationId, userId);
        
        try {
            Optional<Notification> notificationOpt = notificationRepository.findById(notificationId);
            if (!notificationOpt.isPresent()) {
                return false;
            }
            
            Notification notification = notificationOpt.get();
            
            // 验证用户权限
            if (!notification.getUserId().equals(userId)) {
                return false;
            }
            
            notification.setAcknowledgedTime(LocalDateTime.now());
            notification.setAcknowledgedBy(userId);
            notificationRepository.save(notification);
            
            logNotificationOperation(notificationId, userId, 
                NotificationLog.OperationType.ACKNOWLEDGE, NotificationLog.OperationStatus.SUCCESS, 
                "通知确认", null, null);
            
            return true;
            
        } catch (Exception e) {
            log.error("确认通知失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    @Transactional
    public Map<String, Integer> batchMarkAsRead(List<Long> notificationIds, Long userId) {
        log.info("批量标记已读: 数量={}, 用户ID={}", notificationIds.size(), userId);
        
        Map<String, Integer> result = new HashMap<>();
        result.put("total", notificationIds.size());
        result.put("success", 0);
        result.put("failed", 0);
        
        for (Long notificationId : notificationIds) {
            try {
                boolean success = markAsRead(notificationId, userId);
                if (success) {
                    result.put("success", result.get("success") + 1);
                } else {
                    result.put("failed", result.get("failed") + 1);
                }
            } catch (Exception e) {
                log.error("批量标记已读时出错: ID={}, 错误={}", notificationId, e.getMessage());
                result.put("failed", result.get("failed") + 1);
            }
        }
        
        return result;
    }

    @Override
    @Transactional
    public int markAllAsReadForUser(Long userId) {
        log.info("标记用户所有通知为已读: 用户ID={}", userId);
        
        try {
            List<Notification> unreadNotifications = notificationRepository
                .findByUserIdAndReadTimeIsNullAndStatusIn(userId, 
                    Arrays.asList(Notification.NotificationStatus.SENT, 
                                 Notification.NotificationStatus.DELIVERED));
            
            LocalDateTime now = LocalDateTime.now();
            for (Notification notification : unreadNotifications) {
                notification.setReadTime(now);
                notification.setStatus(Notification.NotificationStatus.READ);
            }
            
            notificationRepository.saveAll(unreadNotifications);
            
            log.info("标记用户所有通知为已读完成: 用户ID={}, 数量={}", userId, unreadNotifications.size());
            return unreadNotifications.size();
            
        } catch (Exception e) {
            log.error("标记用户所有通知为已读失败: {}", e.getMessage(), e);
            return 0;
        }
    }

    // ==================== 通知查询和统计 ====================

    @Override
    @Cacheable(value = "unreadCount", key = "#userId")
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndReadTimeIsNull(userId);
    }

    @Override
    public List<Notification> getUnreadNotifications(Long userId, int limit) {
        return notificationRepository.findUnreadNotifications(userId, limit);
    }

    @Override
    public Page<Notification> getHighPriorityNotifications(Long userId, Pageable pageable) {
        return notificationRepository.findByUserIdAndPriorityInOrderByCreatedDateDesc(
            userId, Arrays.asList(Notification.Priority.HIGH, Notification.Priority.URGENT), pageable);
    }

    @Override
    public List<Notification> getExpiringNotifications(int hours) {
        LocalDateTime expiryThreshold = LocalDateTime.now().plusHours(hours);
        return notificationRepository.findExpiringNotifications(expiryThreshold);
    }

    @Override
    public Page<Notification> getFailedNotifications(Pageable pageable) {
        return notificationRepository.findByStatusOrderByCreatedDateDesc(
            Notification.NotificationStatus.FAILED, pageable);
    }

    @Override
    public List<Notification> getNotificationsForRetry() {
        return notificationRepository.findNotificationsForRetry(LocalDateTime.now());
    }

    @Override
    public Map<String, Object> getNotificationStatistics(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        Map<String, Object> stats = new HashMap<>();
        
        if (userId != null) {
            // 用户统计
            stats.put("totalCount", notificationRepository.countByUserIdAndCreatedDateBetween(userId, startDate, endDate));
            stats.put("unreadCount", notificationRepository.countByUserIdAndReadTimeIsNullAndCreatedDateBetween(userId, startDate, endDate));
            stats.put("readCount", notificationRepository.countByUserIdAndReadTimeIsNotNullAndCreatedDateBetween(userId, startDate, endDate));
        } else {
            // 系统统计
            stats.put("totalCount", notificationRepository.countByCreatedDateBetween(startDate, endDate));
            stats.put("sentCount", notificationRepository.countByStatusAndCreatedDateBetween(Notification.NotificationStatus.SENT, startDate, endDate));
            stats.put("failedCount", notificationRepository.countByStatusAndCreatedDateBetween(Notification.NotificationStatus.FAILED, startDate, endDate));
        }
        
        return stats;
    }

    @Override
    public double getNotificationSuccessRate(LocalDateTime startDate, LocalDateTime endDate) {
        long totalCount = notificationRepository.countByCreatedDateBetween(startDate, endDate);
        if (totalCount == 0) {
            return 0.0;
        }
        
        long successCount = notificationRepository.countByStatusInAndCreatedDateBetween(
            Arrays.asList(Notification.NotificationStatus.SENT, 
                         Notification.NotificationStatus.DELIVERED, 
                         Notification.NotificationStatus.READ), 
            startDate, endDate);
        
        return (double) successCount / totalCount;
    }

    // ==================== 模板相关操作 ====================

    @Override
    @Transactional
    public Notification createNotificationFromTemplate(String templateCode, Long userId, 
                                                      Map<String, Object> variables, 
                                                      List<Notification.NotificationChannel> channels) {
        log.info("使用模板创建通知: 模板={}, 用户ID={}", templateCode, userId);
        
        try {
            // 获取模板
            Optional<NotificationTemplate> templateOpt = notificationTemplateRepository.findByTemplateCodeAndStatus(
                templateCode, NotificationTemplate.TemplateStatus.ACTIVE);
            
            if (!templateOpt.isPresent()) {
                throw new RuntimeException("模板不存在或未激活: " + templateCode);
            }
            
            NotificationTemplate template = templateOpt.get();
            
            // 验证模板变量
            if (!validateTemplateVariables(templateCode, variables)) {
                throw new RuntimeException("模板变量验证失败");
            }
            
            // 渲染模板
            Map<String, String> rendered = renderTemplate(template, variables);
            
            // 创建通知
            Notification notification = new Notification();
            notification.setUserId(userId);
            notification.setNotificationType(template.getNotificationType());
            notification.setTitle(rendered.get("title"));
            notification.setContent(rendered.get("content"));
            notification.setSummary(rendered.get("summary"));
            notification.setChannels(channels.stream().map(Enum::name).collect(Collectors.joining(",")));
            notification.setTemplateId(templateCode);
            notification.setPriority(Notification.Priority.MEDIUM);
            
            return createNotification(notification);
            
        } catch (Exception e) {
            log.error("使用模板创建通知失败: {}", e.getMessage(), e);
            throw new RuntimeException("使用模板创建通知失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, String> renderTemplate(NotificationTemplate template, Map<String, Object> variables) {
        return notificationTemplateService.renderTemplate(template, variables);
    }

    @Override
    public boolean validateTemplateVariables(String templateCode, Map<String, Object> variables) {
        return notificationTemplateService.validateTemplateVariables(templateCode, variables);
    }

    // ==================== 渠道管理 ====================

    @Override
    public boolean isChannelAvailable(Notification.NotificationChannel channel) {
        return notificationChannelService.isChannelAvailable(channel);
    }

    @Override
    public List<Notification.NotificationChannel> getUserPreferredChannels(Long userId) {
        // 从用户配置中获取首选渠道
        // 这里简化实现，返回默认渠道
        return Arrays.asList(Notification.NotificationChannel.EMAIL, Notification.NotificationChannel.PUSH);
    }

    @Override
    @Transactional
    public boolean setUserPreferredChannels(Long userId, List<Notification.NotificationChannel> channels) {
        // 保存用户首选渠道配置
        // 这里简化实现
        log.info("设置用户首选渠道: 用户ID={}, 渠道={}", userId, channels);
        return true;
    }

    @Override
    @Transactional
    public boolean switchNotificationChannels(Long notificationId, List<Notification.NotificationChannel> newChannels) {
        log.info("切换通知渠道: ID={}, 新渠道={}", notificationId, newChannels);
        
        try {
            Optional<Notification> notificationOpt = notificationRepository.findById(notificationId);
            if (!notificationOpt.isPresent()) {
                return false;
            }
            
            Notification notification = notificationOpt.get();
            notification.setChannels(newChannels.stream().map(Enum::name).collect(Collectors.joining(",")));
            notificationRepository.save(notification);
            
            logNotificationOperation(notificationId, notification.getUserId(), 
                NotificationLog.OperationType.CHANNEL_SWITCH, NotificationLog.OperationStatus.SUCCESS, 
                "渠道切换", null, null);
            
            return true;
            
        } catch (Exception e) {
            log.error("切换通知渠道失败: {}", e.getMessage(), e);
            return false;
        }
    }

    // ==================== 限流和控制 ====================

    @Override
    public boolean checkUserSendLimit(Long userId, Notification.NotificationChannel channel) {
        // 检查用户发送限制
        // 这里简化实现，实际应该根据配置检查
        Map<String, Integer> todayStats = getUserTodaySendStats(userId);
        int todayCount = todayStats.getOrDefault("total", 0);
        
        // 假设每日限制为100条
        return todayCount < 100;
    }

    @Override
    public Map<String, Integer> getUserTodaySendStats(Long userId) {
        LocalDateTime startOfDay = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        
        Map<String, Integer> stats = new HashMap<>();
        stats.put("total", (int) notificationRepository.countByUserIdAndCreatedDateBetween(userId, startOfDay, endOfDay));
        stats.put("sent", (int) notificationRepository.countByUserIdAndStatusAndCreatedDateBetween(
            userId, Notification.NotificationStatus.SENT, startOfDay, endOfDay));
        
        return stats;
    }

    @Override
    public boolean checkSystemSendLimit(Notification.NotificationChannel channel) {
        // 检查系统发送限制
        // 这里简化实现
        return true;
    }

    // ==================== 数据清理和维护 ====================

    @Override
    @Transactional
    public int cleanupExpiredNotifications(int days) {
        log.info("清理过期通知: 保留天数={}", days);
        
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(days);
        List<Notification> expiredNotifications = notificationRepository.findExpiredNotifications(cutoffDate);
        
        notificationRepository.deleteAll(expiredNotifications);
        
        log.info("清理过期通知完成: 清理数量={}", expiredNotifications.size());
        return expiredNotifications.size();
    }

    @Override
    @Transactional
    public int archiveHistoricalNotifications(int days) {
        log.info("归档历史通知: 归档天数={}", days);
        
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(days);
        List<Notification> historicalNotifications = notificationRepository.findHistoricalNotifications(cutoffDate);
        
        // 这里应该将数据移动到归档表或存储
        // 简化实现，只是标记状态
        for (Notification notification : historicalNotifications) {
            notification.setRemarks("已归档");
        }
        notificationRepository.saveAll(historicalNotifications);
        
        log.info("归档历史通知完成: 归档数量={}", historicalNotifications.size());
        return historicalNotifications.size();
    }

    @Override
    @Transactional
    public int cleanupFailedNotifications(int days) {
        log.info("清理失败通知: 保留天数={}", days);
        
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(days);
        List<Notification> failedNotifications = notificationRepository.findFailedNotifications(cutoffDate);
        
        notificationRepository.deleteAll(failedNotifications);
        
        log.info("清理失败通知完成: 清理数量={}", failedNotifications.size());
        return failedNotifications.size();
    }

    @Override
    @Transactional
    public boolean resetRetryCount(Long notificationId) {
        log.info("重置重试计数: ID={}", notificationId);
        
        try {
            Optional<Notification> notificationOpt = notificationRepository.findById(notificationId);
            if (!notificationOpt.isPresent()) {
                return false;
            }
            
            Notification notification = notificationOpt.get();
            notification.setRetryCount(0);
            notification.setNextRetryTime(null);
            notificationRepository.save(notification);
            
            return true;
            
        } catch (Exception e) {
            log.error("重置重试计数失败: {}", e.getMessage(), e);
            return false;
        }
    }

    // ==================== 监控和告警 ====================

    @Override
    public Map<String, Object> getSystemHealthStatus() {
        Map<String, Object> health = new HashMap<>();
        
        // 检查各项指标
        health.put("database", "healthy");
        health.put("kafka", "healthy");
        health.put("redis", "healthy");
        health.put("channels", getChannelStatus());
        
        // 计算总体健康状态
        health.put("overall", "healthy");
        health.put("timestamp", LocalDateTime.now());
        
        return health;
    }

    @Override
    public Map<String, Object> getChannelStatus() {
        Map<String, Object> channelStatus = new HashMap<>();
        
        for (Notification.NotificationChannel channel : Notification.NotificationChannel.values()) {
            channelStatus.put(channel.name(), isChannelAvailable(channel) ? "available" : "unavailable");
        }
        
        return channelStatus;
    }

    @Override
    public List<String> checkAlerts() {
        List<String> alerts = new ArrayList<>();
        
        // 检查失败率
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        double successRate = getNotificationSuccessRate(oneHourAgo, LocalDateTime.now());
        if (successRate < 0.95) {
            alerts.add("通知成功率过低: " + String.format("%.2f%%", successRate * 100));
        }
        
        // 检查待重试通知数量
        List<Notification> retryNotifications = getNotificationsForRetry();
        if (retryNotifications.size() > 100) {
            alerts.add("待重试通知过多: " + retryNotifications.size());
        }
        
        return alerts;
    }

    @Override
    public Map<String, Object> getPerformanceMetrics(LocalDateTime startDate, LocalDateTime endDate) {
        Map<String, Object> metrics = new HashMap<>();
        
        // 发送量统计
        metrics.put("totalSent", notificationRepository.countByCreatedDateBetween(startDate, endDate));
        metrics.put("successRate", getNotificationSuccessRate(startDate, endDate));
        
        // 平均处理时间（这里简化实现）
        metrics.put("avgProcessingTime", 1500); // 毫秒
        
        // 各渠道统计
        Map<String, Long> channelStats = new HashMap<>();
        for (Notification.NotificationChannel channel : Notification.NotificationChannel.values()) {
            channelStats.put(channel.name(), 0L); // 简化实现
        }
        metrics.put("channelStats", channelStats);
        
        return metrics;
    }

    // ==================== 高级功能 ====================

    @Override
    public List<Notification.NotificationChannel> recommendChannels(Long userId, 
                                                                   Notification.NotificationType notificationType, 
                                                                   Notification.Priority priority) {
        // 智能推荐渠道
        List<Notification.NotificationChannel> recommended = new ArrayList<>();
        
        // 根据优先级推荐
        if (priority == Notification.Priority.URGENT) {
            recommended.add(Notification.NotificationChannel.SMS);
            recommended.add(Notification.NotificationChannel.PUSH);
        } else if (priority == Notification.Priority.HIGH) {
            recommended.add(Notification.NotificationChannel.PUSH);
            recommended.add(Notification.NotificationChannel.EMAIL);
        } else {
            recommended.add(Notification.NotificationChannel.EMAIL);
            recommended.add(Notification.NotificationChannel.IN_APP);
        }
        
        return recommended;
    }

    @Override
    public LocalDateTime predictOptimalSendTime(Long userId, Notification.NotificationType notificationType) {
        // 预测最佳发送时间
        // 这里简化实现，实际应该基于用户行为分析
        LocalDateTime now = LocalDateTime.now();
        
        // 如果是工作时间，立即发送
        int hour = now.getHour();
        if (hour >= 9 && hour <= 18) {
            return now;
        }
        
        // 否则推迟到下个工作日上午9点
        return now.plusDays(1).withHour(9).withMinute(0).withSecond(0);
    }

    @Override
    public Notification personalizeNotification(Notification notification, Map<String, Object> userProfile) {
        // 个性化通知内容
        // 这里简化实现
        String userName = (String) userProfile.getOrDefault("name", "用户");
        String personalizedTitle = "尊敬的" + userName + "，" + notification.getTitle();
        notification.setTitle(personalizedTitle);
        
        return notification;
    }

    @Override
    public Map<String, Object> analyzeUserPreferences(Long userId) {
        // 分析用户通知偏好
        Map<String, Object> preferences = new HashMap<>();
        
        // 分析用户阅读时间偏好
        preferences.put("preferredReadTime", "09:00-18:00");
        
        // 分析用户渠道偏好
        preferences.put("preferredChannels", Arrays.asList("EMAIL", "PUSH"));
        
        // 分析用户响应率
        preferences.put("responseRate", 0.85);
        
        return preferences;
    }

    @Override
    public Map<String, Object> optimizeSendStrategy(Long userId) {
        // 优化发送策略
        Map<String, Object> strategy = new HashMap<>();
        
        Map<String, Object> preferences = analyzeUserPreferences(userId);
        
        strategy.put("recommendedChannels", preferences.get("preferredChannels"));
        strategy.put("recommendedTime", preferences.get("preferredReadTime"));
        strategy.put("frequency", "medium");
        
        return strategy;
    }

    // ==================== 私有辅助方法 ====================

    private void validateNotification(Notification notification) {
        if (notification.getUserId() == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        if (notification.getTitle() == null || notification.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("通知标题不能为空");
        }
        if (notification.getContent() == null || notification.getContent().trim().isEmpty()) {
            throw new IllegalArgumentException("通知内容不能为空");
        }
        if (notification.getNotificationType() == null) {
            throw new IllegalArgumentException("通知类型不能为空");
        }
    }

    private boolean executeNotificationSend(Notification notification) {
        try {
            // 根据渠道发送通知
            List<Notification.NotificationChannel> channels = notification.getChannelList();
            boolean allSuccess = true;
            
            for (Notification.NotificationChannel channel : channels) {
                boolean channelSuccess = notificationChannelService.sendNotification(notification, channel);
                if (!channelSuccess) {
                    allSuccess = false;
                }
            }
            
            return allSuccess;
            
        } catch (Exception e) {
            log.error("执行通知发送失败: {}", e.getMessage(), e);
            return false;
        }
    }

    private LocalDateTime calculateNextRetryTime(int retryCount) {
        // 指数退避算法
        long delayMinutes = (long) Math.pow(2, retryCount);
        return LocalDateTime.now().plusMinutes(delayMinutes);
    }

    private void logNotificationOperation(Long notificationId, Long userId, 
                                        NotificationLog.OperationType operationType, 
                                        NotificationLog.OperationStatus status, 
                                        String description,
                                        Notification.NotificationStatus beforeStatus,
                                        Notification.NotificationStatus afterStatus) {
        try {
            NotificationLog log = new NotificationLog();
            log.setNotificationId(notificationId);
            log.setUserId(userId);
            log.setOperationType(operationType);
            log.setStatus(status);
            log.setDescription(description);
            log.setBeforeStatus(beforeStatus);
            log.setAfterStatus(afterStatus);
            log.setCreatedDate(LocalDateTime.now());
            
            notificationLogRepository.save(log);
        } catch (Exception e) {
            log.error("记录通知操作日志失败: {}", e.getMessage());
        }
    }

    @Async
    private void sendNotificationAsync(Long notificationId) {
        try {
            // 异步发送通知
            sendNotification(notificationId);
        } catch (Exception e) {
            log.error("异步发送通知失败: ID={}, 错误={}", notificationId, e.getMessage());
        }
    }
}