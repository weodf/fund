package com.wmp.notification.controller;

import com.wmp.notification.entity.Notification;
import com.wmp.notification.entity.Notification.NotificationStatus;
import com.wmp.notification.entity.Notification.NotificationType;
import com.wmp.notification.entity.Notification.Priority;
import com.wmp.notification.service.NotificationService;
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
 * 通知控制器
 * 提供通知相关的REST API接口
 *
 * @author WMP Team
 * @version 1.0
 * @since 2024-01-01
 */
@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Validated
@Tag(name = "通知管理", description = "通知相关的API接口")
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * 创建通知
     *
     * @param notification 通知信息
     * @return 创建的通知
     */
    @PostMapping
    @Operation(summary = "创建通知", description = "创建一个新的通知")
    public ResponseEntity<Notification> createNotification(
            @Valid @RequestBody Notification notification) {
        System.out.println("Creating notification for user: {}", notification.getUserId());
        Notification created = notificationService.createNotification(notification);
        return ResponseEntity.ok(created);
    }

    /**
     * 批量创建通知
     *
     * @param notifications 通知列表
     * @return 创建的通知列表
     */
    @PostMapping("/batch")
    @Operation(summary = "批量创建通知", description = "批量创建多个通知")
    public ResponseEntity<List<Notification>> createNotifications(
            @Valid @RequestBody @NotEmpty List<Notification> notifications) {
        log.info("Creating {} notifications", notifications.size());
        List<Notification> created = notificationService.createNotifications(notifications);
        return ResponseEntity.ok(created);
    }

    /**
     * 通过模板创建通知
     *
     * @param templateId      模板ID
     * @param userId          用户ID
     * @param templateVariables 模板变量
     * @return 创建的通知
     */
    @PostMapping("/template/{templateId}")
    @Operation(summary = "通过模板创建通知", description = "使用指定模板创建通知")
    public ResponseEntity<Notification> createNotificationFromTemplate(
            @PathVariable @NotBlank String templateId,
            @RequestParam @NotBlank String userId,
            @RequestBody Map<String, Object> templateVariables) {
        log.info("Creating notification from template: {} for user: {}", templateId, userId);
        Notification created = notificationService.createNotificationFromTemplate(templateId, userId, templateVariables);
        return ResponseEntity.ok(created);
    }

    /**
     * 根据ID查询通知
     *
     * @param id 通知ID
     * @return 通知信息
     */
    @GetMapping("/{id}")
    @Operation(summary = "查询通知详情", description = "根据ID查询通知详细信息")
    public ResponseEntity<Notification> getNotificationById(
            @PathVariable @NotBlank String id) {
        System.out.println("Getting notification by id: {}", id);
        Notification notification = notificationService.getNotificationById(id);
        return ResponseEntity.ok(notification);
    }

    /**
     * 根据用户ID查询通知列表
     *
     * @param userId   用户ID
     * @param pageable 分页参数
     * @return 通知分页列表
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "查询用户通知", description = "根据用户ID查询通知列表")
    public ResponseEntity<Page<Notification>> getNotificationsByUserId(
            @PathVariable @NotBlank String userId,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting notifications for user: {}", userId);
        Page<Notification> notifications = notificationService.getNotificationsByUserId(userId, pageable);
        return ResponseEntity.ok(notifications);
    }

    /**
     * 根据用户ID和类型查询通知列表
     *
     * @param userId   用户ID
     * @param type     通知类型
     * @param pageable 分页参数
     * @return 通知分页列表
     */
    @GetMapping("/user/{userId}/type/{type}")
    @Operation(summary = "按类型查询用户通知", description = "根据用户ID和通知类型查询通知列表")
    public ResponseEntity<Page<Notification>> getNotificationsByUserIdAndType(
            @PathVariable @NotBlank String userId,
            @PathVariable NotificationType type,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting notifications for user: {} with type: {}", userId, type);
        Page<Notification> notifications = notificationService.getNotificationsByUserIdAndType(userId, type, pageable);
        return ResponseEntity.ok(notifications);
    }

    /**
     * 根据用户ID和状态查询通知列表
     *
     * @param userId   用户ID
     * @param status   通知状态
     * @param pageable 分页参数
     * @return 通知分页列表
     */
    @GetMapping("/user/{userId}/status/{status}")
    @Operation(summary = "按状态查询用户通知", description = "根据用户ID和通知状态查询通知列表")
    public ResponseEntity<Page<Notification>> getNotificationsByUserIdAndStatus(
            @PathVariable @NotBlank String userId,
            @PathVariable NotificationStatus status,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting notifications for user: {} with status: {}", userId, status);
        Page<Notification> notifications = notificationService.getNotificationsByUserIdAndStatus(userId, status, pageable);
        return ResponseEntity.ok(notifications);
    }

    /**
     * 查询用户未读通知
     *
     * @param userId   用户ID
     * @param pageable 分页参数
     * @return 未读通知分页列表
     */
    @GetMapping("/user/{userId}/unread")
    @Operation(summary = "查询用户未读通知", description = "查询指定用户的未读通知列表")
    public ResponseEntity<Page<Notification>> getUnreadNotificationsByUserId(
            @PathVariable @NotBlank String userId,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting unread notifications for user: {}", userId);
        Page<Notification> notifications = notificationService.getUnreadNotificationsByUserId(userId, pageable);
        return ResponseEntity.ok(notifications);
    }

    /**
     * 查询用户高优先级通知
     *
     * @param userId   用户ID
     * @param pageable 分页参数
     * @return 高优先级通知分页列表
     */
    @GetMapping("/user/{userId}/high-priority")
    @Operation(summary = "查询用户高优先级通知", description = "查询指定用户的高优先级通知列表")
    public ResponseEntity<Page<Notification>> getHighPriorityNotificationsByUserId(
            @PathVariable @NotBlank String userId,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting high priority notifications for user: {}", userId);
        Page<Notification> notifications = notificationService.getHighPriorityNotificationsByUserId(userId, pageable);
        return ResponseEntity.ok(notifications);
    }

    /**
     * 查询用户即将过期的通知
     *
     * @param userId   用户ID
     * @param hours    小时数（即将过期的时间范围）
     * @param pageable 分页参数
     * @return 即将过期的通知分页列表
     */
    @GetMapping("/user/{userId}/expiring")
    @Operation(summary = "查询用户即将过期通知", description = "查询指定用户即将过期的通知列表")
    public ResponseEntity<Page<Notification>> getExpiringNotificationsByUserId(
            @PathVariable @NotBlank String userId,
            @RequestParam(defaultValue = "24") int hours,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting expiring notifications for user: {} within {} hours", userId, hours);
        Page<Notification> notifications = notificationService.getExpiringNotificationsByUserId(userId, hours, pageable);
        return ResponseEntity.ok(notifications);
    }

    /**
     * 更新通知
     *
     * @param id           通知ID
     * @param notification 更新的通知信息
     * @return 更新后的通知
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新通知", description = "更新指定ID的通知信息")
    public ResponseEntity<Notification> updateNotification(
            @PathVariable @NotBlank String id,
            @Valid @RequestBody Notification notification) {
        log.info("Updating notification: {}", id);
        notification.setId(id);
        Notification updated = notificationService.updateNotification(notification);
        return ResponseEntity.ok(updated);
    }

    /**
     * 删除通知
     *
     * @param id 通知ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除通知", description = "删除指定ID的通知")
    public ResponseEntity<Void> deleteNotification(
            @PathVariable @NotBlank String id) {
        log.info("Deleting notification: {}", id);
        notificationService.deleteNotification(id);
        return ResponseEntity.ok().build();
    }

    /**
     * 批量删除通知
     *
     * @param ids 通知ID列表
     * @return 删除结果
     */
    @DeleteMapping("/batch")
    @Operation(summary = "批量删除通知", description = "批量删除多个通知")
    public ResponseEntity<Void> deleteNotifications(
            @RequestBody @NotEmpty List<String> ids) {
        log.info("Deleting {} notifications", ids.size());
        notificationService.deleteNotifications(ids);
        return ResponseEntity.ok().build();
    }

    /**
     * 立即发送通知
     *
     * @param id 通知ID
     * @return 发送结果
     */
    @PostMapping("/{id}/send")
    @Operation(summary = "立即发送通知", description = "立即发送指定ID的通知")
    public ResponseEntity<Boolean> sendNotification(
            @PathVariable @NotBlank String id) {
        log.info("Sending notification: {}", id);
        boolean result = notificationService.sendNotification(id);
        return ResponseEntity.ok(result);
    }

    /**
     * 批量发送通知
     *
     * @param ids 通知ID列表
     * @return 发送结果
     */
    @PostMapping("/batch/send")
    @Operation(summary = "批量发送通知", description = "批量发送多个通知")
    public ResponseEntity<Map<String, Boolean>> sendNotifications(
            @RequestBody @NotEmpty List<String> ids) {
        log.info("Sending {} notifications", ids.size());
        Map<String, Boolean> results = notificationService.sendNotifications(ids);
        return ResponseEntity.ok(results);
    }

    /**
     * 定时发送通知
     *
     * @param id           通知ID
     * @param scheduledTime 计划发送时间
     * @return 定时发送结果
     */
    @PostMapping("/{id}/schedule")
    @Operation(summary = "定时发送通知", description = "设置通知的定时发送时间")
    public ResponseEntity<Boolean> scheduleNotification(
            @PathVariable @NotBlank String id,
            @RequestParam LocalDateTime scheduledTime) {
        log.info("Scheduling notification: {} for time: {}", id, scheduledTime);
        boolean result = notificationService.scheduleNotification(id, scheduledTime);
        return ResponseEntity.ok(result);
    }

    /**
     * 重试发送通知
     *
     * @param id 通知ID
     * @return 重试结果
     */
    @PostMapping("/{id}/retry")
    @Operation(summary = "重试发送通知", description = "重试发送失败的通知")
    public ResponseEntity<Boolean> retryNotification(
            @PathVariable @NotBlank String id) {
        log.info("Retrying notification: {}", id);
        boolean result = notificationService.retryNotification(id);
        return ResponseEntity.ok(result);
    }

    /**
     * 取消发送通知
     *
     * @param id 通知ID
     * @return 取消结果
     */
    @PostMapping("/{id}/cancel")
    @Operation(summary = "取消发送通知", description = "取消待发送或定时发送的通知")
    public ResponseEntity<Boolean> cancelNotification(
            @PathVariable @NotBlank String id) {
        log.info("Cancelling notification: {}", id);
        boolean result = notificationService.cancelNotification(id);
        return ResponseEntity.ok(result);
    }

    /**
     * 更新通知状态
     *
     * @param id     通知ID
     * @param status 新状态
     * @return 更新结果
     */
    @PutMapping("/{id}/status")
    @Operation(summary = "更新通知状态", description = "更新指定通知的状态")
    public ResponseEntity<Boolean> updateNotificationStatus(
            @PathVariable @NotBlank String id,
            @RequestParam NotificationStatus status) {
        log.info("Updating notification status: {} to {}", id, status);
        boolean result = notificationService.updateNotificationStatus(id, status);
        return ResponseEntity.ok(result);
    }

    /**
     * 标记通知为已读
     *
     * @param id 通知ID
     * @return 标记结果
     */
    @PutMapping("/{id}/read")
    @Operation(summary = "标记通知为已读", description = "将指定通知标记为已读状态")
    public ResponseEntity<Boolean> markNotificationAsRead(
            @PathVariable @NotBlank String id) {
        log.info("Marking notification as read: {}", id);
        boolean result = notificationService.markNotificationAsRead(id);
        return ResponseEntity.ok(result);
    }

    /**
     * 确认通知
     *
     * @param id          通知ID
     * @param confirmedBy 确认人ID
     * @return 确认结果
     */
    @PutMapping("/{id}/confirm")
    @Operation(summary = "确认通知", description = "确认指定的通知")
    public ResponseEntity<Boolean> confirmNotification(
            @PathVariable @NotBlank String id,
            @RequestParam @NotBlank String confirmedBy) {
        log.info("Confirming notification: {} by user: {}", id, confirmedBy);
        boolean result = notificationService.confirmNotification(id, confirmedBy);
        return ResponseEntity.ok(result);
    }

    /**
     * 批量标记通知为已读
     *
     * @param ids 通知ID列表
     * @return 标记结果
     */
    @PutMapping("/batch/read")
    @Operation(summary = "批量标记通知为已读", description = "批量将多个通知标记为已读状态")
    public ResponseEntity<Map<String, Boolean>> markNotificationsAsRead(
            @RequestBody @NotEmpty List<String> ids) {
        log.info("Marking {} notifications as read", ids.size());
        Map<String, Boolean> results = notificationService.markNotificationsAsRead(ids);
        return ResponseEntity.ok(results);
    }

    /**
     * 标记用户所有通知为已读
     *
     * @param userId 用户ID
     * @return 标记结果
     */
    @PutMapping("/user/{userId}/read-all")
    @Operation(summary = "标记用户所有通知为已读", description = "将指定用户的所有未读通知标记为已读")
    public ResponseEntity<Integer> markAllNotificationsAsReadByUserId(
            @PathVariable @NotBlank String userId) {
        log.info("Marking all notifications as read for user: {}", userId);
        int count = notificationService.markAllNotificationsAsReadByUserId(userId);
        return ResponseEntity.ok(count);
    }

    /**
     * 统计用户未读通知数量
     *
     * @param userId 用户ID
     * @return 未读通知数量
     */
    @GetMapping("/user/{userId}/unread-count")
    @Operation(summary = "统计用户未读通知数量", description = "获取指定用户的未读通知数量")
    public ResponseEntity<Long> getUnreadNotificationCount(
            @PathVariable @NotBlank String userId) {
        log.debug("Getting unread notification count for user: {}", userId);
        long count = notificationService.getUnreadNotificationCount(userId);
        return ResponseEntity.ok(count);
    }

    /**
     * 获取通知发送成功率
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 发送成功率
     */
    @GetMapping("/statistics/success-rate")
    @Operation(summary = "获取通知发送成功率", description = "获取指定时间范围内的通知发送成功率")
    public ResponseEntity<Double> getNotificationSuccessRate(
            @RequestParam LocalDateTime startTime,
            @RequestParam LocalDateTime endTime) {
        log.debug("Getting notification success rate from {} to {}", startTime, endTime);
        double successRate = notificationService.getNotificationSuccessRate(startTime, endTime);
        return ResponseEntity.ok(successRate);
    }

    /**
     * 获取通知统计信息
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 统计信息
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取通知统计信息", description = "获取指定时间范围内的通知统计信息")
    public ResponseEntity<Map<String, Object>> getNotificationStatistics(
            @RequestParam LocalDateTime startTime,
            @RequestParam LocalDateTime endTime) {
        log.debug("Getting notification statistics from {} to {}", startTime, endTime);
        Map<String, Object> statistics = notificationService.getNotificationStatistics(startTime, endTime);
        return ResponseEntity.ok(statistics);
    }
}