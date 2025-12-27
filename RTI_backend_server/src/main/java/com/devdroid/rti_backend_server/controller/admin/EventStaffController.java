package com.devdroid.rti_backend_server.controller.admin;

import com.devdroid.rti_backend_server.dto.ApiResponse;
import com.devdroid.rti_backend_server.entity.EventStaff;
import com.devdroid.rti_backend_server.entity.StaffRole;
import com.devdroid.rti_backend_server.service.EventStaffService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * EVENT STAFF MANAGEMENT MODULE
 * Assign and manage staff for specific events
 */
@RestController
@RequestMapping("/admin/events/{eventId}/staff")
@RequiredArgsConstructor
@PreAuthorize("hasRole('EVENT_ADMIN')")
public class EventStaffController {

    private final EventStaffService eventStaffService;

    /**
     * Assign staff to an event
     * POST /api/admin/events/{eventId}/staff/{staffUserId}?role=CHECKIN
     */
    @PostMapping("/{staffUserId}")
    public ResponseEntity<ApiResponse<Void>> assignStaff(
        @PathVariable Long eventId,
        @PathVariable Long staffUserId,
        @RequestParam StaffRole role,
        jakarta.servlet.http.HttpServletRequest request
    ) {
        try {
            Long adminId = (Long) request.getAttribute("userId");

            eventStaffService.assignStaffToEvent(
                eventId,
                staffUserId,
                role,
                adminId
            );

            return ResponseEntity.ok(ApiResponse.success("Staff assigned successfully", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get all staff assigned to an event
     * GET /api/admin/events/{eventId}/staff
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<EventStaff>>> getEventStaff(
        @PathVariable Long eventId
    ) {
        List<EventStaff> staff = eventStaffService.getEventStaff(eventId);
        return ResponseEntity.ok(ApiResponse.success(staff));
    }

    /**
     * Remove staff from an event
     * DELETE /api/admin/events/{eventId}/staff/{staffUserId}
     */
    @DeleteMapping("/{staffUserId}")
    public ResponseEntity<ApiResponse<Void>> removeStaff(
        @PathVariable Long eventId,
        @PathVariable Long staffUserId
    ) {
        try {
            eventStaffService.removeStaffFromEvent(eventId, staffUserId);
            return ResponseEntity.ok(ApiResponse.success("Staff removed successfully", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}
