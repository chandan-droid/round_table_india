package com.devdroid.rti_backend_server.controller.user;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * USER NOTIFICATION MODULE
 * View and manage notifications
 * 🔒 SECURED: Role-based access + Ownership validation
 */
@RestController
@RequestMapping("/user/notifications")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
@CrossOrigin(origins = "*")
public class UserNotificationController {

    private final NotificationService notificationService;

    /**
     * Get notifications for logged-in user
     * GET /api/user/notifications?page=0&size=20
     * ✅ FIXED: No memberId in URL, uses token + pagination
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<NotificationDTO>>> getMyNotifications(
            @RequestAttribute("userId") Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<NotificationDTO> notifications = notificationService.getNotificationsByUserId(userId, pageable);
        return ResponseEntity.ok(ApiResponse.success(notifications));
    }

    /**
     * Get notifications for specific member
     * GET /api/user/notifications/member/{memberId}
     * ✅ FIXED: Validates ownership
     */
    @GetMapping("/member/{memberId}")
    public ResponseEntity<ApiResponse<List<NotificationDTO>>> getNotificationsByMember(
            @PathVariable Long memberId,
            @RequestAttribute("userId") Long userId) {
        try {
            List<NotificationDTO> notifications = notificationService.getNotificationsByMemberId(memberId, userId);
            return ResponseEntity.ok(ApiResponse.success(notifications));
        } catch (RuntimeException e) {
            return ResponseEntity.status(403)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Mark notification as read
     * PUT /api/user/notifications/{notificationId}/read
     * ✅ NEW: Mark notification as read with ownership validation
     */
    @PutMapping("/{notificationId}/read")
    public ResponseEntity<ApiResponse<Void>> markAsRead(
            @PathVariable Long notificationId,
            @RequestAttribute("userId") Long userId) {
        try {
            notificationService.markAsRead(notificationId, userId);
            return ResponseEntity.ok(ApiResponse.success("Notification marked as read", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Mark all notifications as read
     * PUT /api/user/notifications/read-all
     * ✅ NEW: Mark all user notifications as read
     */
    @PutMapping("/read-all")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead(
            @RequestAttribute("userId") Long userId) {
        notificationService.markAllAsRead(userId);
        return ResponseEntity.ok(ApiResponse.success("All notifications marked as read", null));
    }

    /**
     * Delete notification
     * DELETE /api/user/notifications/{notificationId}
     * ✅ NEW: Delete notification with ownership validation
     */
    @DeleteMapping("/{notificationId}")
    public ResponseEntity<ApiResponse<Void>> deleteNotification(
            @PathVariable Long notificationId,
            @RequestAttribute("userId") Long userId) {
        try {
            notificationService.deleteNotification(notificationId, userId);
            return ResponseEntity.ok(ApiResponse.success("Notification deleted", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get unread notification count
     * GET /api/user/notifications/unread-count
     * ✅ NEW: Get count of unread notifications
     */
    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Long>> getUnreadCount(
            @RequestAttribute("userId") Long userId) {
        Long count = notificationService.getUnreadCount(userId);
        return ResponseEntity.ok(ApiResponse.success(count));
    }
}
