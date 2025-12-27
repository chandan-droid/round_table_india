package com.devdroid.rti_backend_server.controller.eventadmin;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.service.EventStaffService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * EVENT ADMIN - STAFF MANAGEMENT MODULE (VERY IMPORTANT)
 * Create, assign, and manage staff for events
 */
@RestController
@RequestMapping("/event-admin/events/{eventId}/staff")
@RequiredArgsConstructor
@PreAuthorize("hasRole('EVENT_ADMIN')")
@CrossOrigin(origins = "*")
public class EventAdminStaffController {

    private final EventStaffService eventStaffService;

    /**
     * 5.1 Create Staff User
     * POST /api/event-admin/events/{eventId}/staff
     * Creates a new user with STAFF role and assigns to the event
     */
    @PostMapping
    public ResponseEntity<ApiResponse<EventStaffDTO>> createStaffUser(
            @PathVariable Long eventId,
            @Valid @RequestBody StaffCreateDTO dto,
            @RequestAttribute("userId") Long userId) {
        try {
            EventStaffDTO staff = eventStaffService.createStaffUserAndAssign(eventId, dto, userId);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Staff user created and assigned successfully", staff));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 5.2 Assign Existing Staff
     * POST /api/event-admin/events/{eventId}/staff/{staffUserId}
     * Assigns an existing STAFF user to the event
     */
    @PostMapping("/{staffUserId}")
    public ResponseEntity<ApiResponse<EventStaffDTO>> assignExistingStaff(
            @PathVariable Long eventId,
            @PathVariable Long staffUserId,
            @Valid @RequestBody StaffAssignDTO dto,
            @RequestAttribute("userId") Long userId) {
        try {
            EventStaffDTO staff = eventStaffService.assignExistingStaff(eventId, staffUserId, dto, userId);
            return ResponseEntity.ok(ApiResponse.success("Staff assigned to event successfully", staff));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 5.3 Update Staff Role
     * PUT /api/event-admin/events/{eventId}/staff/{staffUserId}/role
     * Updates the role of a staff member assigned to the event
     */
    @PutMapping("/{staffUserId}/role")
    public ResponseEntity<ApiResponse<EventStaffDTO>> updateStaffRole(
            @PathVariable Long eventId,
            @PathVariable Long staffUserId,
            @Valid @RequestBody StaffRoleUpdateDTO dto) {

        try {
            EventStaffDTO staff = eventStaffService.updateStaffRole(eventId, staffUserId, dto);
            return ResponseEntity.ok(ApiResponse.success("Staff role updated successfully", staff));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }

    }

    /**
     * 5.4 Remove Staff from Event
     * DELETE /api/event-admin/events/{eventId}/staff/{staffUserId}
     * Soft removes staff from event (status = REMOVED)
     */
    @DeleteMapping("/{staffUserId}")
    public ResponseEntity<ApiResponse<Void>> removeStaff(
            @PathVariable Long eventId,
            @PathVariable Long staffUserId) {
        try {
            eventStaffService.removeStaffFromEvent(eventId, staffUserId);
            return ResponseEntity.ok(ApiResponse.success("Staff removed from event successfully", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 5.5 View Event Staff
     * GET /api/event-admin/events/{eventId}/staff
     * Returns all staff members assigned to the event
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<EventStaffDTO>>> getEventStaff(
            @PathVariable Long eventId) {
        try {
            List<EventStaffDTO> staff = eventStaffService.getEventStaffList(eventId);
            return ResponseEntity.ok(ApiResponse.success(staff));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}

