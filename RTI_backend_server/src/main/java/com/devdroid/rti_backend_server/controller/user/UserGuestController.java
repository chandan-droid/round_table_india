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
 * USER GUEST MODULE
 * Family member and guest management
 * 🔒 SECURED: Role-based access + Ownership validation
 */
@RestController
@RequestMapping("/user/guests")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
@CrossOrigin(origins = "*")
public class UserGuestController {

    private final MemberService memberService;

    /**
     * Add family member or guest
     * POST /api/user/guests/add
     * Validates member ownership
     */
    @PostMapping("/add")
    public ResponseEntity<ApiResponse<GuestDTO>> addGuest(
            @Valid @RequestBody GuestCreateDTO dto,
            @RequestAttribute("userId") Long userId) {
        try {
            GuestDTO guest = memberService.addGuest(dto, userId);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Guest added successfully. QR code generated.", guest));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get all guests for a member
     * GET /api/user/guests/{memberId}
     * ✅ FIXED: Validates member ownership
     */
    @GetMapping("/{memberId}")
    public ResponseEntity<ApiResponse<List<GuestDTO>>> getGuests(
            @PathVariable Long memberId,
            @RequestAttribute("userId") Long userId) {
        try {
            List<GuestDTO> guests = memberService.getGuestsByMemberId(memberId, userId);
            return ResponseEntity.ok(ApiResponse.success(guests));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get all guests for logged-in user's registrations
     * GET /api/user/guests/my-guests
     * ✅ NEW: Get all user's guests across all events
     */
    @GetMapping("/my-guests")
    public ResponseEntity<ApiResponse<List<GuestDTO>>> getMyGuests(
            @RequestAttribute("userId") Long userId) {
        List<GuestDTO> guests = memberService.getAllGuestsByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(guests));
    }

    /**
     * Update guest information
     * PUT /api/user/guests/{guestId}
     * ✅ NEW: Update guest details with ownership validation
     */
    @PutMapping("/{guestId}")
    public ResponseEntity<ApiResponse<GuestDTO>> updateGuest(
            @PathVariable Long guestId,
            @Valid @RequestBody GuestCreateDTO dto,
            @RequestAttribute("userId") Long userId) {
        try {
            GuestDTO guest = memberService.updateGuest(guestId, dto, userId);
            return ResponseEntity.ok(ApiResponse.success("Guest updated successfully", guest));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Delete/Remove guest
     * DELETE /api/user/guests/{guestId}
     * ✅ NEW: Remove guest with ownership validation
     */
    @DeleteMapping("/{guestId}")
    public ResponseEntity<ApiResponse<Void>> deleteGuest(
            @PathVariable Long guestId,
            @RequestAttribute("userId") Long userId) {
        try {
            memberService.deleteGuest(guestId, userId);
            return ResponseEntity.ok(ApiResponse.success("Guest removed successfully", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}
