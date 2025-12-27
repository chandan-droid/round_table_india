package com.devdroid.rti_backend_server.controller.user;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * USER PAYMENT MODULE
 * Payment processing and tracking
 * 🔒 SECURED: Role-based access + Ownership validation
 */
@RestController
@RequestMapping("/user/payment")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
@CrossOrigin(origins = "*")
public class UserPaymentController {

    private final PaymentService paymentService;

    /**
     * Initiate payment for registration
     * POST /api/user/payment/initiate
     * ✅ FIXED: Validates ownership
     */
    @PostMapping("/initiate")
    public ResponseEntity<ApiResponse<PaymentDTO>> initiatePayment(
            @Valid @RequestBody PaymentCreateDTO dto,
            @RequestAttribute("userId") Long userId) {
        try {
            PaymentDTO payment = paymentService.initiatePayment(dto, userId);
            return ResponseEntity.ok(ApiResponse.success("Payment initiated", payment));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get payment status for logged-in user's member
     * GET /api/user/payment/member/{memberId}
     * ✅ FIXED: Validates ownership
     */
    @GetMapping("/member/{memberId}")
    public ResponseEntity<ApiResponse<List<PaymentDTO>>> getPaymentStatus(
            @PathVariable Long memberId,
            @RequestAttribute("userId") Long userId) {
        try {
            List<PaymentDTO> payments = paymentService.getPaymentsByMemberId(memberId, userId);
            return ResponseEntity.ok(ApiResponse.success(payments));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get all payments for logged-in user
     * GET /api/user/payment/my-payments
     * ✅ NEW: Get all user payments
     */
    @GetMapping("/my-payments")
    public ResponseEntity<ApiResponse<List<PaymentDTO>>> getMyPayments(
            @RequestAttribute("userId") Long userId) {
        List<PaymentDTO> payments = paymentService.getPaymentsByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(payments));
    }

    /**
     * Verify payment callback/webhook
     * POST /api/user/payment/webhook
     * ✅ NEW: Payment gateway webhook handler
     * Note: This endpoint may need to be public depending on payment gateway
     */
    @PostMapping("/webhook")
    @PreAuthorize("permitAll()") // Public endpoint for payment gateway callbacks
    public ResponseEntity<ApiResponse<Void>> handlePaymentWebhook(
            @RequestBody PaymentWebhookDTO webhookData) {
        try {
            paymentService.handlePaymentWebhook(webhookData);
            return ResponseEntity.ok(ApiResponse.success("Webhook processed", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Verify payment manually
     * POST /api/user/payment/verify
     * ✅ NEW: Manual payment verification
     */
    @PostMapping("/verify")
    public ResponseEntity<ApiResponse<PaymentDTO>> verifyPayment(
            @Valid @RequestBody PaymentVerificationDTO dto,
            @RequestAttribute("userId") Long userId) {
        try {
            PaymentDTO payment = paymentService.verifyPayment(dto, userId);
            return ResponseEntity.ok(ApiResponse.success("Payment verified successfully", payment));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

//    /**
//     * Request refund
//     * POST /api/user/payment/{paymentId}/refund
//     * Refund request
//     */
//    @PostMapping("/{paymentId}/refund")
//    public ResponseEntity<ApiResponse<Void>> requestRefund(
//            @PathVariable Long paymentId,
//            @RequestAttribute("userId") Long userId,
//            @RequestBody(required = false) RefundRequestDTO refundRequest) {
//        try {
//            paymentService.requestRefund(paymentId, userId, refundRequest);
//            return ResponseEntity.ok(ApiResponse.success("Refund request submitted", null));
//        } catch (RuntimeException e) {
//            return ResponseEntity.badRequest()
//                    .body(ApiResponse.error(e.getMessage()));
//        }
//    }
}
