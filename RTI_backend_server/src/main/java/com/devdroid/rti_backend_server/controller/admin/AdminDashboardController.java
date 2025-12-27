package com.devdroid.rti_backend_server.controller.admin;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.repository.CheckInRepository;
import com.devdroid.rti_backend_server.repository.MemberRepository;
import com.devdroid.rti_backend_server.repository.PaymentRepository;
import com.devdroid.rti_backend_server.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * ADMIN DASHBOARD MODULE
 * Real-time statistics and analytics
 */
@RestController
@RequestMapping("/admin/dashboard")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminDashboardController {

    private final EventService eventService;
    private final MemberRepository memberRepository;
    private final CheckInRepository checkInRepository;
    private final PaymentRepository paymentRepository;

    /**
     * Get dashboard overview statistics
     * GET /api/admin/dashboard/stats
     */
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<DashboardStatsDTO>> getDashboardStats() {
        DashboardStatsDTO stats = new DashboardStatsDTO();

        stats.setTotalEvents((long) eventService.getAllEvents().size());
        stats.setActiveEvents((long) eventService.getActiveEvents().size());
        stats.setTotalMembers(memberRepository.count());
        stats.setTotalCheckIns(checkInRepository.count());

        Long pendingPayments = (long) paymentRepository.findByPaymentStatus(
            com.devdroid.rti_backend_server.entity.Payment.PaymentStatus.PENDING
        ).size();
        stats.setPendingPayments(pendingPayments);

        Double totalRevenue = paymentRepository.findByPaymentStatus(
            com.devdroid.rti_backend_server.entity.Payment.PaymentStatus.SUCCESS
        ).stream()
        .mapToDouble(p -> p.getAmount().doubleValue())
        .sum();
        stats.setTotalRevenue(totalRevenue.longValue());

        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    /**
     * Get detailed event statistics
     * GET /api/admin/dashboard/event/{eventId}/stats
     */
    @GetMapping("/event/{eventId}/stats")
    public ResponseEntity<ApiResponse<EventStatsDTO>> getEventStats(
            @PathVariable Long eventId) {
        EventStatsDTO stats = eventService.getEventStats(eventId);
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}

