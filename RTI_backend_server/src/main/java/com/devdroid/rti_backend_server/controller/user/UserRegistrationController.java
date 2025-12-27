package com.devdroid.rti_backend_server.controller.user;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.service.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * USER REGISTRATION MODULE
 * Event registration and member management
 * 🔒 SECURED: Role-based access + Ownership validation
 */
@RestController
@RequestMapping("/user/registration")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
@CrossOrigin(origins = "*")
public class UserRegistrationController {

    private final MemberService memberService;

    /**
     * Register for an event
     * POST /api/user/registration/register
     * ✅ FIXED: Uses userId from token
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<MemberDTO>> registerForEvent(
            @Valid @RequestBody MemberRegistrationDTO dto,
            @RequestAttribute("userId") Long userId) {
        // Validate that the userId in DTO matches the authenticated user
        if (!dto.getUserId().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("You can only register for yourself"));
        }

        MemberDTO member = memberService.registerMember(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Registration successful. Please proceed to payment.", member));
    }

    /**
     * Register for an event along with guests in one request
     * POST /api/user/registration/register-with-guests
     * Validates that the authenticated user matches the request userId
     */
    @PostMapping("/register-with-guests")
    public ResponseEntity<ApiResponse<MemberWithGuestsDTO>> registerWithGuests(
            @Valid @RequestBody MemberRegistrationWithGuestsDTO dto,
            @RequestAttribute("userId") Long userId) {
        // Validate that the userId in DTO matches the authenticated user
        if (!dto.getUserId().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("You can only register for yourself"));
        }

        MemberWithGuestsDTO result = memberService.registerMemberWithGuests(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Registration successful. Member and guests created.", result));
    }

    /**
     * Get member profile with QR code
     * GET /api/user/registration/profile/{memberId}
     * ✅ FIXED: Validates ownership
     */
    @GetMapping("/profile/{memberId}")
    public ResponseEntity<ApiResponse<MemberDTO>> getMemberProfile(
            @PathVariable Long memberId,
            @RequestAttribute("userId") Long userId) {
        MemberDTO member = memberService.getMemberWithGuests(memberId);

        // Validate ownership
        if (!member.getUserId().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Access denied"));
        }

        return ResponseEntity.ok(ApiResponse.success(member));
    }

    /**
     * Get all registrations for logged-in user
     * GET /api/user/registration/my-registrations
     * ✅ FIXED: No ID in URL, uses token
     */
    @GetMapping("/my-registrations")
    public ResponseEntity<ApiResponse<List<MemberDTO>>> getMyRegistrations(
            @RequestAttribute("userId") Long userId) {
        List<MemberDTO> registrations = memberService.getMembersByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(registrations));
    }

    /**
     * Check registration status for an event
     * GET /api/user/registration/status/{eventId}
     * Check if user is registered for event
     */
    @GetMapping("/status/{eventId}")
    public ResponseEntity<ApiResponse<MemberDTO>> getRegistrationStatus(
            @PathVariable Long eventId,
            @RequestAttribute("userId") Long userId) {
        try {
            MemberDTO member = memberService.getRegistrationStatus(userId, eventId);
            return ResponseEntity.ok(ApiResponse.success(member));
        } catch (RuntimeException e) {
            return ResponseEntity.ok(ApiResponse.success("Not registered", null));
        }
    }

    /**
     * Cancel registration
     * DELETE /api/user/registration/{memberId}/cancel
     * ✅ NEW: Cancel registration with ownership validation
     */
//    @DeleteMapping("/{memberId}/cancel")
//    public ResponseEntity<ApiResponse<Void>> cancelRegistration(
//            @PathVariable Long memberId,
//            @RequestAttribute("userId") Long userId) {
//        try {
//            memberService.cancelRegistration(memberId, userId);
//            return ResponseEntity.ok(ApiResponse.success("Registration cancelled successfully", null));
//        } catch (RuntimeException e) {
//            return ResponseEntity.badRequest()
//                    .body(ApiResponse.error(e.getMessage()));
//        }
//    }

    /**
     * Calculate total price for existing member and guests
     * GET /api/user/registration/{memberId}/price
     * Get price breakdown for member and guests
     */
    @GetMapping("/{memberId}/price")
    public ResponseEntity<ApiResponse<PriceCalculationDTO>> getPriceCalculation(
            @PathVariable Long memberId,
            @RequestAttribute("userId") Long userId) {
        try {
            PriceCalculationDTO priceCalculation = memberService.calculateTotalPrice(memberId, userId);
            return ResponseEntity.ok(ApiResponse.success(priceCalculation));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Calculate total price for registration preview
     * POST /api/user/registration/calculate-price
     * ✅ NEW: Calculate price before registration
     */
    @PostMapping("/calculate-price")
    public ResponseEntity<ApiResponse<PriceCalculationDTO>> calculatePrice(
            @RequestParam Long eventId,
            @RequestParam String memberType,
            @RequestBody(required = false) List<GuestCreateDTO> guests,
            @RequestAttribute("userId") Long userId) {
        try {
            List<GuestCreateDTO> guestList = guests != null ? guests : List.of();
            PriceCalculationDTO priceCalculation = memberService.calculateTotalPriceByEvent(
                eventId, memberType, guestList, userId);
            return ResponseEntity.ok(ApiResponse.success(priceCalculation));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}
