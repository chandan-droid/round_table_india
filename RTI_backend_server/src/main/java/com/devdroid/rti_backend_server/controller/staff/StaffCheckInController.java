package com.devdroid.rti_backend_server.controller.staff;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.service.CheckInService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * STAFF CHECK-IN MODULE
 * QR code scanning and check-in management
 */
@RestController
@RequestMapping("/staff/checkin")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StaffCheckInController {

    private final CheckInService checkInService;

    /**
     * Scan QR code for event entry check-in
     * POST /api/staff/checkin/scan
     */
    @PostMapping("/scan")
    @PreAuthorize("@eventStaffAuth.hasAccess(#dto.eventId, 'CHECKIN')")
    public ResponseEntity<ApiResponse<CheckInDTO>> performCheckIn(
            @Valid @RequestBody CheckInRequestDTO dto) {
        try {
            CheckInDTO checkIn = checkInService.performCheckIn(dto);
            return ResponseEntity.ok(ApiResponse.success("Check-in successful", checkIn));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get check-in history for an event
     * GET /api/staff/checkin/event/{eventId}
     */
    @GetMapping("/event/{eventId}")
    @PreAuthorize("@eventStaffAuth.hasAccess(#eventId, 'CHECKIN')")
    public ResponseEntity<ApiResponse<List<CheckInDTO>>> getEventCheckIns(
            @PathVariable Long eventId) {
        List<CheckInDTO> checkIns = checkInService.getCheckInsByEventId(eventId);
        return ResponseEntity.ok(ApiResponse.success(checkIns));
    }

    /**
     * Get check-in count for live monitoring
     * GET /api/staff/checkin/count/{eventId}
     */
    @GetMapping("/count/{eventId}")
    @PreAuthorize("@eventStaffAuth.hasAccess(#eventId, 'CHECKIN')")
    public ResponseEntity<ApiResponse<Long>> getCheckInCount(
            @PathVariable Long eventId) {
        Long count = checkInService.getCheckInCount(eventId);
        return ResponseEntity.ok(ApiResponse.success("Current check-in count", count));
    }
}
