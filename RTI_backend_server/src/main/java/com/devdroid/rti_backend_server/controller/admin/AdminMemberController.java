package com.devdroid.rti_backend_server.controller.admin;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.entity.Member;
import com.devdroid.rti_backend_server.repository.GuestRepository;
import com.devdroid.rti_backend_server.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ADMIN MEMBER MANAGEMENT MODULE
 * Member and guest management
 */
@RestController
@RequestMapping("/admin/members")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminMemberController {

    private final MemberRepository memberRepository;
    private final GuestRepository guestRepository;

    /**
     * Get all registrations for an event with filters
     * GET /api/admin/members/event/{eventId}
     */
    @GetMapping("/event/{eventId}")
    public ResponseEntity<ApiResponse<List<Member>>> getEventRegistrations(
            @PathVariable Long eventId,
            @RequestParam(required = false) String paymentStatus,
            @RequestParam(required = false) String memberType,
            @RequestParam(required = false) Boolean checkedIn) {

        List<Member> members;

        if (paymentStatus != null) {
            members = memberRepository.findByEventEventIdAndPaymentStatus(
                eventId,
                Member.PaymentStatus.valueOf(paymentStatus)
            );
        } else if (memberType != null) {
            members = memberRepository.findByEventEventIdAndMemberType(
                eventId,
                Member.MemberType.valueOf(memberType)
            );
        } else if (checkedIn != null) {
            members = memberRepository.findByEventEventIdAndCheckedIn(eventId, checkedIn);
        } else {
            members = memberRepository.findByEventEventId(eventId);
        }

        return ResponseEntity.ok(ApiResponse.success(members));
    }

    /**
     * Get all guests for an event
     * GET /api/admin/members/event/{eventId}/guests
     */
    @GetMapping("/event/{eventId}/guests")
    public ResponseEntity<ApiResponse<Long>> getEventGuests(@PathVariable Long eventId) {
        Long guestCount = guestRepository.countByEventId(eventId);
        return ResponseEntity.ok(ApiResponse.success("Total guests", guestCount));
    }

    /**
     * Get family tree (main member + guests)
     * GET /api/admin/members/{memberId}/family-tree
     */
    @GetMapping("/{memberId}/family-tree")
    public ResponseEntity<ApiResponse<?>> getFamilyTree(@PathVariable Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("Member not found"));

        List<com.devdroid.rti_backend_server.entity.Guest> guests = guestRepository.findByMemberMemberId(memberId);

        Map<String, Object> familyTree = new HashMap<>();
        familyTree.put("mainMember", member);
        familyTree.put("guests", guests);
        familyTree.put("totalHeadcount", 1 + guests.size());

        return ResponseEntity.ok(ApiResponse.success(familyTree));
    }
}

