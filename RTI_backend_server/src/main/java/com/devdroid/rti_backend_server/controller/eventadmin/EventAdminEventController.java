package com.devdroid.rti_backend_server.controller.eventadmin;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * EVENT ADMIN - EVENT MANAGEMENT MODULE
 * Event creation, submission, and management workflows
 */
@RestController
@RequestMapping("/event-admin/events")
@RequiredArgsConstructor
@PreAuthorize("hasRole('EVENT_ADMIN')")
@CrossOrigin(origins = "*")
public class EventAdminEventController {

    private final EventService eventService;

    /**
     * 2.1 Create Event (Draft)
     * POST /api/event-admin/events
     */
    @PostMapping
    public ResponseEntity<ApiResponse<EventDTO>> createEvent(
            @Valid @RequestBody EventCreateDTO dto,
            @RequestAttribute("userId") Long userId) {
        try {
            EventDTO event = eventService.createEventForEventAdmin(dto, userId);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Event created as DRAFT", event));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 2.2 Update Event (Before Approval)
     * PUT /api/event-admin/events/{eventId}
     * Allowed only when status = DRAFT or REJECTED
     */
    @PutMapping("/{eventId}")
    public ResponseEntity<ApiResponse<EventDTO>> updateEvent(
            @PathVariable Long eventId,
            @Valid @RequestBody EventCreateDTO dto,
            @RequestAttribute("userId") Long userId) {
        try {
            EventDTO event = eventService.updateEventForEventAdmin(eventId, dto, userId);
            return ResponseEntity.ok(ApiResponse.success("Event updated successfully", event));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 2.3 Submit Event for Approval
     * POST /api/event-admin/events/{eventId}/submit
     * Changes status: DRAFT → PENDING_APPROVAL
     */
    @PostMapping("/{eventId}/submit")
    public ResponseEntity<ApiResponse<EventDTO>> submitForApproval(
            @PathVariable Long eventId,
            @RequestAttribute("userId") Long userId) {
        try {
            EventDTO event = eventService.submitEventForApproval(eventId, userId);
            return ResponseEntity.ok(ApiResponse.success("Event submitted for approval", event));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 2.4 View Own Events
     * GET /api/event-admin/events
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<EventDTO>>> getMyEvents(
            @RequestAttribute("userId") Long userId) {
        List<EventDTO> events = eventService.getEventsByCreator(userId);
        return ResponseEntity.ok(ApiResponse.success(events));
    }

    /**
     * 2.5 View Single Event Details
     * GET /api/event-admin/events/{eventId}
     */
    @GetMapping("/{eventId}")
    public ResponseEntity<ApiResponse<EventDTO>> getEventById(
            @PathVariable Long eventId) {
        try {
            EventDTO event = eventService.getEventById(eventId);
            return ResponseEntity.ok(ApiResponse.success(event));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 2.6 Cancel Event
     * POST /api/event-admin/events/{eventId}/cancel
     * Allowed when status != COMPLETED
     */
    @PostMapping("/{eventId}/cancel")
    public ResponseEntity<ApiResponse<EventDTO>> cancelEvent(
            @PathVariable Long eventId,
            @RequestAttribute("userId") Long userId) {
        try {
            EventDTO event = eventService.cancelEvent(eventId, userId);
            return ResponseEntity.ok(ApiResponse.success("Event cancelled successfully", event));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}
