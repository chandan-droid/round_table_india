package com.devdroid.rti_backend_server.controller.eventadmin;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.service.EventStatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * EVENT ADMIN - CHECK-IN & FOOD MONITORING MODULE
 * View real-time statistics for check-ins and food consumption
 */
@RestController
@RequestMapping("/event-admin/events/{eventId}")
@RequiredArgsConstructor
@PreAuthorize("hasRole('EVENT_ADMIN')")
@CrossOrigin(origins = "*")
public class EventAdminMonitoringController {

    private final EventStatsService statsService;

    /**
     * 7.1 View Check-in Stats
     * GET /api/event-admin/events/{eventId}/checkins/stats
     */
    @GetMapping("/checkins/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCheckInStats(
            @PathVariable Long eventId) {
        try {
            Map<String, Object> stats = statsService.getCheckInStats(eventId);
            return ResponseEntity.ok(ApiResponse.success(stats));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 7.2 View Food Consumption
     * GET /api/event-admin/events/{eventId}/food/stats
     */
    @GetMapping("/food/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getFoodStats(
            @PathVariable Long eventId) {
        try {
            Map<String, Object> stats = statsService.getFoodConsumptionStats(eventId);
            return ResponseEntity.ok(ApiResponse.success(stats));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}
