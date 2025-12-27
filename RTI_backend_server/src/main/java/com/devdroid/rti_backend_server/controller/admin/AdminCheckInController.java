package com.devdroid.rti_backend_server.controller.admin;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.entity.CheckIn;
import com.devdroid.rti_backend_server.repository.CheckInRepository;
import com.devdroid.rti_backend_server.repository.GuestRepository;
import com.devdroid.rti_backend_server.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ADMIN CHECK-IN MONITORING MODULE
 * Real-time check-in analytics
 */
@RestController
@RequestMapping("/admin/checkins")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminCheckInController {

    private final CheckInRepository checkInRepository;
    private final MemberRepository memberRepository;
    private final GuestRepository guestRepository;

    /**
     * Get live check-in count
     * GET /api/admin/checkins/event/{eventId}/live
     */
    @GetMapping("/event/{eventId}/live")
    public ResponseEntity<ApiResponse<?>> getLiveCheckInCount(@PathVariable Long eventId) {
        Long memberCheckIns = memberRepository.countCheckedInByEventId(eventId);
        Long guestCheckIns = guestRepository.countCheckedInByEventId(eventId);
        Long totalCheckIns = memberCheckIns + guestCheckIns;

        Map<String, Object> checkInData = new HashMap<>();
        checkInData.put("memberCheckIns", memberCheckIns);
        checkInData.put("guestCheckIns", guestCheckIns);
        checkInData.put("totalCheckIns", totalCheckIns);
        checkInData.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(ApiResponse.success(checkInData));
    }

    /**
     * Get check-in timeline
     * GET /api/admin/checkins/event/{eventId}
     */
    @GetMapping("/event/{eventId}")
    public ResponseEntity<ApiResponse<List<CheckIn>>> getCheckInTimeline(
            @PathVariable Long eventId) {
        List<CheckIn> checkIns = checkInRepository.findByEventEventId(eventId);
        return ResponseEntity.ok(ApiResponse.success(checkIns));
    }
}

