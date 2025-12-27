package com.devdroid.rti_backend_server.controller.eventadmin;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.service.FeedbackService;
import com.devdroid.rti_backend_server.service.DeviceLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * EVENT ADMIN - FEEDBACK & AUDIT MODULE
 * View feedback and staff activity logs
 */
@RestController
@RequestMapping("/event-admin/events/{eventId}")
@RequiredArgsConstructor
@PreAuthorize("hasRole('EVENT_ADMIN')")
@CrossOrigin(origins = "*")
public class EventAdminFeedbackController {

    private final FeedbackService feedbackService;
    private final DeviceLogService deviceLogService;

    /**
     * 10.1 View Feedback
     * GET /api/event-admin/events/{eventId}/feedback
     */
    @GetMapping("/feedback")
    public ResponseEntity<ApiResponse<List<FeedbackDTO>>> getEventFeedback(
            @PathVariable Long eventId) {
        try {
            List<FeedbackDTO> feedback = feedbackService.getEventFeedback(eventId);
            return ResponseEntity.ok(ApiResponse.success(feedback));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 10.2 View Staff Activity Logs
     * GET /api/event-admin/events/{eventId}/staff/logs
     */
    @GetMapping("/staff/logs")
    public ResponseEntity<ApiResponse<List<DeviceLogDTO>>> getStaffActivityLogs(
            @PathVariable Long eventId,
            @RequestParam(required = false) String actionType,
            @RequestParam(required = false) Long staffUserId) {
        try {
            List<DeviceLogDTO> logs = deviceLogService.getEventStaffLogs(eventId, actionType, staffUserId);
            return ResponseEntity.ok(ApiResponse.success(logs));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}
