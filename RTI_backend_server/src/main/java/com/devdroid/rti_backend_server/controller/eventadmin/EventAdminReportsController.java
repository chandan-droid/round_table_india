package com.devdroid.rti_backend_server.controller.eventadmin;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * EVENT ADMIN - REPORTS & ANALYTICS MODULE
 * Generate reports for attendance, payments, and food usage
 */
@RestController
@RequestMapping("/event-admin/events/{eventId}/reports")
@RequiredArgsConstructor
@PreAuthorize("hasRole('EVENT_ADMIN')")
@CrossOrigin(origins = "*")
public class EventAdminReportsController {

    private final ReportService reportService;

    /**
     * 8.1 Attendance Report
     * GET /api/event-admin/events/{eventId}/reports/attendance
     */
    @GetMapping("/attendance")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAttendanceReport(
            @PathVariable Long eventId) {
        try {
            Map<String, Object> report = reportService.generateAttendanceReport(eventId);
            return ResponseEntity.ok(ApiResponse.success(report));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 8.2 Payment Report
     * GET /api/event-admin/events/{eventId}/reports/payments
     */
    @GetMapping("/payments")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPaymentReport(
            @PathVariable Long eventId) {
        try {
            Map<String, Object> report = reportService.generatePaymentReport(eventId);
            return ResponseEntity.ok(ApiResponse.success(report));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 8.3 Food Usage Report
     * GET /api/event-admin/events/{eventId}/reports/food
     */
    @GetMapping("/food")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getFoodReport(
            @PathVariable Long eventId) {
        try {
            Map<String, Object> report = reportService.generateFoodUsageReport(eventId);
            return ResponseEntity.ok(ApiResponse.success(report));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}
