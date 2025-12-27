package com.devdroid.rti_backend_server.controller.eventadmin;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.entity.PriceRule;
import com.devdroid.rti_backend_server.service.PriceRuleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * EVENT ADMIN - PRICING MANAGEMENT MODULE
 * Create and manage price rules for events
 */
@RestController
@RequestMapping("/event-admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('EVENT_ADMIN')")
@CrossOrigin(origins = "*")
public class EventAdminPricingController {

    private final PriceRuleService priceRuleService;

    /**
     * 3.1 Create Price Rule
     * POST /api/event-admin/events/{eventId}/price-rules
     */
    @PostMapping("/events/{eventId}/price-rules")
    public ResponseEntity<ApiResponse<PriceRule>> createPriceRule(
            @PathVariable Long eventId,
            @Valid @RequestBody PriceRule priceRule) {
        try {
            PriceRule created = priceRuleService.createPriceRule(eventId, priceRule);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Price rule created successfully", created));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 3.2 Update Price Rule
     * PUT /api/event-admin/price-rules/{priceRuleId}
     */
    @PutMapping("/price-rules/{priceRuleId}")
    public ResponseEntity<ApiResponse<PriceRule>> updatePriceRule(
            @PathVariable Long priceRuleId,
            @Valid @RequestBody PriceRule priceRule) {
        try {
            PriceRule updated = priceRuleService.updatePriceRule(priceRuleId, priceRule);
            return ResponseEntity.ok(ApiResponse.success("Price rule updated successfully", updated));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 3.3 Activate / Deactivate Price Rule
     * PATCH /api/event-admin/price-rules/{priceRuleId}/status
     */
    @PatchMapping("/price-rules/{priceRuleId}/status")
    public ResponseEntity<ApiResponse<PriceRule>> togglePriceRuleStatus(
            @PathVariable Long priceRuleId,
            @RequestParam Boolean active) {
        try {
            PriceRule updated = priceRuleService.togglePriceRuleStatus(priceRuleId, active);
            return ResponseEntity.ok(ApiResponse.success("Price rule status updated", updated));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 3.4 View Price Rules
     * GET /api/event-admin/events/{eventId}/price-rules
     */
    @GetMapping("/events/{eventId}/price-rules")
    public ResponseEntity<ApiResponse<List<PriceRule>>> getPriceRules(
            @PathVariable Long eventId) {
        List<PriceRule> rules = priceRuleService.getPriceRulesByEvent(eventId);
        return ResponseEntity.ok(ApiResponse.success(rules));
    }
}
