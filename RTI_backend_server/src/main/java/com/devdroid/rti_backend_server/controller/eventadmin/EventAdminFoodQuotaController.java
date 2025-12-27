package com.devdroid.rti_backend_server.controller.eventadmin;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.entity.EventFoodQuota;
import com.devdroid.rti_backend_server.service.FoodQuotaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * EVENT ADMIN - FOOD QUOTA MANAGEMENT MODULE
 * Define and manage food quotas for events
 */
@RestController
@RequestMapping("/event-admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('EVENT_ADMIN')")
@CrossOrigin(origins = "*")
public class EventAdminFoodQuotaController {

    private final FoodQuotaService foodQuotaService;

    /**
     * 4.1 Define Food Quotas
     * POST /api/event-admin/events/{eventId}/food-quotas
     */
    @PostMapping("/events/{eventId}/food-quotas")
    public ResponseEntity<ApiResponse<EventFoodQuota>> createFoodQuota(
            @PathVariable Long eventId,
            @Valid @RequestBody EventFoodQuotaDTO dto) {
        try {
            EventFoodQuota created = foodQuotaService.createFoodQuota(eventId, dto);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Food quota created successfully", created));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 4.2 Update Food Quota
     * PUT /api/event-admin/food-quotas/{quotaId}
     */
    @PutMapping("/food-quotas/{quotaId}")
    public ResponseEntity<ApiResponse<EventFoodQuota>> updateFoodQuota(
            @PathVariable Long quotaId,
            @Valid @RequestBody EventFoodQuotaDTO dto) {
        try {
            EventFoodQuota updated = foodQuotaService.updateFoodQuota(quotaId, dto);
            return ResponseEntity.ok(ApiResponse.success("Food quota updated successfully", updated));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 4.3 View Food Quotas
     * GET /api/event-admin/events/{eventId}/food-quotas
     */
    @GetMapping("/events/{eventId}/food-quotas")
    public ResponseEntity<ApiResponse<List<EventFoodQuota>>> getFoodQuotas(
            @PathVariable Long eventId) {
        List<EventFoodQuota> quotas = foodQuotaService.getFoodQuotasByEvent(eventId);
        return ResponseEntity.ok(ApiResponse.success(quotas));
    }
}
