package com.devdroid.rti_backend_server.controller.eventadmin;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * EVENT ADMIN - MEMBER & GUEST MONITORING MODULE
 * Read-only access to view registered members and their guests
 */
@RestController
@RequestMapping("/event-admin/events/{eventId}")
@RequiredArgsConstructor
@PreAuthorize("hasRole('EVENT_ADMIN')")
@CrossOrigin(origins = "*")
public class EventAdminMemberController {

    private final MemberService memberService;

    /**
     * 6.1 View Registered Members
     * GET /api/event-admin/events/{eventId}/members
     */
    @GetMapping("/members")
    public ResponseEntity<ApiResponse<List<MemberDTO>>> getEventMembers(
            @PathVariable Long eventId,
            @RequestParam(required = false) String paymentStatus,
            @RequestParam(required = false) String memberType,
            @RequestParam(required = false) Boolean checkedIn) {
        try {
            List<MemberDTO> members = memberService.getEventMembers(eventId, paymentStatus, memberType, checkedIn);
            return ResponseEntity.ok(ApiResponse.success(members));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 6.2 View Guests of Member
     * GET /api/event-admin/events/{eventId}/members/{memberId}/guests
     */
    @GetMapping("/members/{memberId}/guests")
    public ResponseEntity<ApiResponse<List<GuestDTO>>> getMemberGuests(
            @PathVariable Long eventId,
            @PathVariable Long memberId) {
        try {
            List<GuestDTO> guests = memberService.getMemberGuests(memberId);
            return ResponseEntity.ok(ApiResponse.success(guests));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}
