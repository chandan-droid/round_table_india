package com.devdroid.rti_backend_server.controller.user;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * USER EVENT MODULE
 * Event browsing and registration for end users
 * 🔒 SECURED: Role-based access
 */
@RestController
@RequestMapping("/user/events")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
@CrossOrigin(origins = "*")
public class UserEventController {

    private final EventService eventService;

    /**
     * Get all upcoming events with pagination and filtering
     * GET /api/user/events/upcoming?page=0&size=10&sort=startDatetime,desc
     * Added pagination, sorting, filtering
     */
    @GetMapping("/upcoming")
    public ResponseEntity<ApiResponse<Page<EventDTO>>> getUpcomingEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "startDatetime,asc") String sort) {

        String[] sortParams = sort.split(",");
        Sort.Direction direction = sortParams.length > 1 && sortParams[1].equalsIgnoreCase("desc")
            ? Sort.Direction.DESC : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortParams[0]));
        Page<EventDTO> events = eventService.getUpcomingEventsPaginated(pageable);

        return ResponseEntity.ok(ApiResponse.success(events));
    }

    /**
     * Get all events with pagination and filtering
     * GET /api/user/events?page=0&size=10&status=APPROVED&sort=startDatetime,desc
     * Added pagination, sorting, filtering
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<EventDTO>>> getAllEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "startDatetime,desc") String sort) {

        String[] sortParams = sort.split(",");
        Sort.Direction direction = sortParams.length > 1 && sortParams[1].equalsIgnoreCase("desc")
            ? Sort.Direction.DESC : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortParams[0]));
        Page<EventDTO> events = eventService.getAllEventsPaginated(pageable,  "APPROVED") ;

        return ResponseEntity.ok(ApiResponse.success(events));
    }

    /**
     * Get event details
     * GET /api/user/events/{eventId}
     * Public read access for authenticated users
     */
    @GetMapping("/{eventId}")
    public ResponseEntity<ApiResponse<EventDTO>> getEventDetails(
            @PathVariable Long eventId) {
        EventDTO event = eventService.getEventById(eventId);
        return ResponseEntity.ok(ApiResponse.success(event));
    }

    /**
     * Search events by name or location
     * GET /api/user/events/search?query=gala&page=0&size=10
     * Search functionality
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<EventDTO>>> searchEvents(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<EventDTO> events = eventService.searchEvents(query, pageable);

        return ResponseEntity.ok(ApiResponse.success(events));
    }
}
