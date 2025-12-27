package com.devdroid.rti_backend_server.controller.eventadmin;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * EVENT ADMIN - NOTIFICATIONS MODULE
 * Send and view notifications to event members
 */
@RestController
@RequestMapping("/event-admin/events/{eventId}/notifications")
@RequiredArgsConstructor
@PreAuthorize("hasRole('EVENT_ADMIN')")
@CrossOrigin(origins = "*")
public class EventAdminNotificationController {

    private final NotificationService notificationService;

    /**
     * 9.1 Send Notification to Event Members
     * POST /api/event-admin/events/{eventId}/notifications
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Void>> sendNotification(
            @PathVariable Long eventId,
            @Valid @RequestBody NotificationDTO dto,
            @RequestAttribute("userId") Long userId) {
        try {
            notificationService.sendEventNotification(eventId, dto, userId);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Notification sent successfully", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 9.2 View Sent Notifications
     * GET /api/event-admin/events/{eventId}/notifications
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<NotificationDTO>>> getNotifications(
            @PathVariable Long eventId) {
        try {
            List<NotificationDTO> notifications = notificationService.getEventNotifications(eventId);
            return ResponseEntity.ok(ApiResponse.success(notifications));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}
