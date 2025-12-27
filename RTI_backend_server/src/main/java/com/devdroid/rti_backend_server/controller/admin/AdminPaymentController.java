package com.devdroid.rti_backend_server.controller.admin;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.entity.Member;
import com.devdroid.rti_backend_server.entity.Payment;
import com.devdroid.rti_backend_server.repository.MemberRepository;
import com.devdroid.rti_backend_server.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * ADMIN PAYMENT MANAGEMENT MODULE
 * Payment tracking and revenue analytics
 */
@RestController
@RequestMapping("/admin/payments")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminPaymentController {

    private final PaymentRepository paymentRepository;
    private final MemberRepository memberRepository;

    /**
     * Get all payments for an event
     * GET /api/admin/payments/event/{eventId}
     */
    @GetMapping("/event/{eventId}")
    public ResponseEntity<ApiResponse<?>> getEventPayments(
            @PathVariable Long eventId,
            @RequestParam(required = false) String status) {

        List<Member> members = memberRepository.findByEventEventId(eventId);
        List<Payment> payments = new ArrayList<>();

        for (Member member : members) {
            payments.addAll(paymentRepository.findByMemberMemberId(member.getMemberId()));
        }

        if (status != null) {
            payments = payments.stream()
                    .filter(p -> p.getPaymentStatus().name().equals(status))
                    .collect(Collectors.toList());
        }

        return ResponseEntity.ok(ApiResponse.success(payments));
    }

    /**
     * Get revenue breakdown
     * GET /api/admin/payments/event/{eventId}/revenue
     */
    @GetMapping("/event/{eventId}/revenue")
    public ResponseEntity<ApiResponse<?>> getRevenueBreakdown(@PathVariable Long eventId) {
        Double totalRevenue = paymentRepository.getTotalRevenueByEventId(eventId);
        Long pendingCount = paymentRepository.countPendingPaymentsByEventId(eventId);

        Map<String, Object> revenue = new HashMap<>();
        revenue.put("totalRevenue", totalRevenue != null ? totalRevenue : 0.0);
        revenue.put("pendingPayments", pendingCount);
        revenue.put("eventId", eventId);

        return ResponseEntity.ok(ApiResponse.success(revenue));
    }

    /**
     * Manual payment status update
     * PUT /api/admin/payments/{paymentId}/status
     */
    @PutMapping("/{paymentId}/status")
    public ResponseEntity<ApiResponse<?>> updatePaymentStatus(
            @PathVariable Long paymentId,
            @RequestParam String status,
            @RequestParam(required = false) String transactionRef) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        payment.setPaymentStatus(Payment.PaymentStatus.valueOf(status));
        if (transactionRef != null) {
            payment.setTransactionRef(transactionRef);
        }

        paymentRepository.save(payment);

        return ResponseEntity.ok(ApiResponse.success("Payment status updated", payment));
    }
}

