package com.devdroid.rti_backend_server.controller.admin;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * ADMIN EVENT MANAGEMENT MODULE
 * CRUD operations for events
 */
@RestController
@RequestMapping("/admin/events")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminEventController {

    private final EventService eventService;

    /**
     * Create new event
     * POST /api/admin/events
     */
    @PostMapping
    public ResponseEntity<ApiResponse<EventDTO>> createEvent(
            @Valid @RequestBody EventCreateDTO dto) {
        EventDTO event = eventService.createEvent(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Event created successfully", event));
    }


    /*
     * Update event
     * PUT /api/admin/events/{eventId}
     */
    @PutMapping("/{eventId}")
    public ResponseEntity<ApiResponse<EventDTO>> updateEvent(
            @PathVariable Long eventId,
            @Valid @RequestBody EventCreateDTO dto) {
        EventDTO event = eventService.updateEvent(eventId, dto);
        return ResponseEntity.ok(ApiResponse.success("Event updated successfully", event));
    }

    /**
     * Delete event
     * DELETE /api/admin/events/{eventId}
     */
    @DeleteMapping("/{eventId}")
    public ResponseEntity<ApiResponse<Void>> deleteEvent(@PathVariable Long eventId) {
        eventService.deleteEvent(eventId);
        return ResponseEntity.ok(ApiResponse.success("Event deleted successfully", null));
    }

    /**
     * Get all events
     * GET /api/admin/events
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<EventDTO>>> getAllEvents() {
        List<EventDTO> events = eventService.getAllEvents();
        return ResponseEntity.ok(ApiResponse.success(events));
    }

    /**
     * Get event by ID
     * GET /api/admin/events/{eventId}
     */
    @GetMapping("/{eventId}")
    public ResponseEntity<ApiResponse<EventDTO>> getEventById(@PathVariable Long eventId) {
        EventDTO event = eventService.getEventById(eventId);
        return ResponseEntity.ok(ApiResponse.success(event));
    }

    /**
     * Approve event
     * POST /api/admin/events/{eventId}/approve
     *
     * Changes event status to APPROVED and records the admin who approved it
     */
    @PostMapping("/{eventId}/approve")
    public ResponseEntity<ApiResponse<EventDTO>> approveEvent(
            @PathVariable Long eventId,
            @RequestAttribute("userId") Long adminUserId) {
        EventDTO event = eventService.approveEvent(eventId, adminUserId);
        return ResponseEntity.ok(ApiResponse.success("Event approved successfully", event));
    }

    /**
     * Reject event
     * POST /api/admin/events/{eventId}/reject
     *
     * Changes event status to REJECTED
     */
    @PostMapping("/{eventId}/reject")
    public ResponseEntity<ApiResponse<EventDTO>> rejectEvent(
            @PathVariable Long eventId,
            @RequestAttribute("userId") Long adminUserId) {
        EventDTO event = eventService.rejectEvent(eventId, adminUserId);
        return ResponseEntity.ok(ApiResponse.success("Event rejected successfully", event));
    }
}
