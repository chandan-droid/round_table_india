package com.devdroid.rti_backend_server.controller.staff;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.service.FoodTrackingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * STAFF FOOD TRACKING MODULE
 * Food and beverage scanning and quota management
 */
@RestController
@RequestMapping("/staff/food")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StaffFoodTrackingController {

    private final FoodTrackingService foodTrackingService;

    /**
     * Scan QR code at food/beverage counter
     * POST /api/staff/food/scan
     */
    @PostMapping("/scan")
    public ResponseEntity<ApiResponse<FoodTrackingDTO>> scanForFood(
            @Valid @RequestBody FoodScanRequestDTO dto) {
        try {
            FoodTrackingDTO tracking = foodTrackingService.scanForFood(dto);

            String message = String.format(
                "Item dispensed. Consumed: %d/%d",
                tracking.getConsumedCount(),
                tracking.getAllowedCount()
            );

            return ResponseEntity.ok(ApiResponse.success(message, tracking));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get food tracking for a specific member
     * GET /api/staff/food/member/{memberId}
     */
    @GetMapping("/member/{memberId}")
    public ResponseEntity<ApiResponse<List<FoodTrackingDTO>>> getMemberFoodTracking(
            @PathVariable Long memberId) {
        List<FoodTrackingDTO> tracking = foodTrackingService.getFoodTrackingByMemberId(memberId);
        return ResponseEntity.ok(ApiResponse.success(tracking));
    }

    /**
     * Get all food tracking for an event (live monitoring)
     * GET /api/staff/food/event/{eventId}
     */
    @GetMapping("/event/{eventId}")
    public ResponseEntity<ApiResponse<List<FoodTrackingDTO>>> getEventFoodTracking(
            @PathVariable Long eventId) {
        List<FoodTrackingDTO> tracking = foodTrackingService.getFoodTrackingByEventId(eventId);
        return ResponseEntity.ok(ApiResponse.success(tracking));
    }
}

