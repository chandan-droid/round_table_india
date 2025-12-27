package com.devdroid.rti_backend_server.controller.admin;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.entity.FoodTracking;
import com.devdroid.rti_backend_server.repository.FoodTrackingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * ADMIN FOOD MONITORING MODULE
 * Food and beverage consumption analytics
 */
@RestController
@RequestMapping("/admin/food")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminFoodController {

    private final FoodTrackingRepository foodTrackingRepository;

    /**
     * Get food/beverage consumption statistics
     * GET /api/admin/food/event/{eventId}/stats
     */
    @GetMapping("/event/{eventId}/stats")
    public ResponseEntity<ApiResponse<List<FoodTracking>>> getFoodStats(
            @PathVariable Long eventId) {
        List<FoodTracking> tracking = foodTrackingRepository.findByEventEventId(eventId);
        return ResponseEntity.ok(ApiResponse.success(tracking));
    }
}

