package com.devdroid.rti_backend_server.service;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.entity.*;
import com.devdroid.rti_backend_server.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final MemberRepository memberRepository;
    private final MemberService memberService;
    private final NotificationService notificationService;

    // Process Payment (Step 2)
    public PaymentDTO processPayment(PaymentCreateDTO dto) {
        Member member = memberRepository.findById(dto.getMemberId())
                .orElseThrow(() -> new RuntimeException("Member not found"));

        Payment payment = new Payment();
        payment.setMember(member);
        payment.setAmount(dto.getAmount());
        payment.setMethod(Payment.PaymentMethod.valueOf(dto.getMethod()));
        payment.setTransactionRef(dto.getTransactionRef());
        payment.setPaymentStatus(Payment.PaymentStatus.PENDING);

        Payment savedPayment = paymentRepository.save(payment);

        return convertToDTO(savedPayment);
    }

    // Update Payment Status (Called by payment gateway webhook)
    public PaymentDTO updatePaymentStatus(Long paymentId, String status, String transactionRef) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        payment.setPaymentStatus(Payment.PaymentStatus.valueOf(status));
        if (transactionRef != null) {
            payment.setTransactionRef(transactionRef);
        }

        Payment updatedPayment = paymentRepository.save(payment);

        // If payment successful, update member status and generate QR code
        if (status.equals("SUCCESS")) {
            Member member = payment.getMember();
            member.setPaymentStatus(Member.PaymentStatus.SUCCESS);
            memberRepository.save(member);

            // Generate QR Code (Step 3)
            String qrCode = memberService.generateQrCodeForMember(member.getMemberId());

            // Send acknowledgment notification
            notificationService.sendPaymentSuccessNotification(member.getMemberId(), qrCode);
        }

        return convertToDTO(updatedPayment);
    }

    /**
     * Initiate payment with ownership validation
     */
    public PaymentDTO initiatePayment(PaymentCreateDTO dto, Long userId) {
        Member member = memberRepository.findById(dto.getMemberId())
                .orElseThrow(() -> new RuntimeException("Member not found"));

        // Validate ownership
        if (!member.getUser().getUserId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        Payment payment = new Payment();
        payment.setMember(member);
        payment.setAmount(dto.getAmount());
        payment.setMethod(Payment.PaymentMethod.valueOf(dto.getMethod()));
        payment.setTransactionRef(dto.getTransactionRef());
        payment.setPaymentStatus(Payment.PaymentStatus.PENDING);

        Payment savedPayment = paymentRepository.save(payment);
        return convertToDTO(savedPayment);
    }

    /**
     * Get payments by member with ownership validation
     */
    public List<PaymentDTO> getPaymentsByMemberId(Long memberId, Long userId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("Member not found"));

        // Validate ownership
        if (!member.getUser().getUserId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        return paymentRepository.findByMemberMemberId(memberId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get all payments for a user
     */
    public List<PaymentDTO> getPaymentsByUserId(Long userId) {
        List<Member> userMembers = memberRepository.findByUserUserId(userId);
        return userMembers.stream()
                .flatMap(member -> paymentRepository.findByMemberMemberId(member.getMemberId()).stream())
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Handle payment webhook from payment gateway
     */
    @Transactional
    public void handlePaymentWebhook(PaymentWebhookDTO webhookData) {
        // TODO: Verify webhook signature for security

        Payment payment = paymentRepository.findByTransactionRef(webhookData.getTransactionRef())
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        payment.setPaymentStatus(Payment.PaymentStatus.valueOf(webhookData.getStatus()));
        paymentRepository.save(payment);

        // If payment successful, update member status and generate QR code
        if (webhookData.getStatus().equals("SUCCESS")) {
            Member member = payment.getMember();
            member.setPaymentStatus(Member.PaymentStatus.SUCCESS);
            memberRepository.save(member);

            String qrCode = memberService.generateQrCodeForMember(member.getMemberId());
            notificationService.sendPaymentSuccessNotification(member.getMemberId(), qrCode);
        }
    }

    /**
     * Verify payment manually
     */
    @Transactional
    public PaymentDTO verifyPayment(PaymentVerificationDTO dto, Long userId) {
        Payment payment = paymentRepository.findById(dto.getPaymentId())
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        // Validate ownership
        if (!payment.getMember().getUser().getUserId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        // Verify transaction reference matches
        if (!payment.getTransactionRef().equals(dto.getTransactionRef())) {
            throw new RuntimeException("Transaction reference mismatch");
        }

        payment.setPaymentStatus(Payment.PaymentStatus.SUCCESS);
        Payment updated = paymentRepository.save(payment);

        // Update member status and generate QR code
        Member member = payment.getMember();
        member.setPaymentStatus(Member.PaymentStatus.SUCCESS);
        memberRepository.save(member);

        String qrCode = memberService.generateQrCodeForMember(member.getMemberId());
        notificationService.sendPaymentSuccessNotification(member.getMemberId(), qrCode);

        return convertToDTO(updated);
    }

//    /**
//     * Request refund
//     */
//    @Transactional
//    public void requestRefund(Long paymentId, Long userId, RefundRequestDTO refundRequest) {
//        Payment payment = paymentRepository.findById(paymentId)
//                .orElseThrow(() -> new RuntimeException("Payment not found"));
//
//        // Validate ownership
//        if (!payment.getMember().getUser().getUserId().equals(userId)) {
//            throw new RuntimeException("Access denied");
//        }
//
//        // Check if payment was successful
//        if (payment.getPaymentStatus() != Payment.PaymentStatus.SUCCESS) {
//            throw new RuntimeException("Can only refund successful payments");
//        }
//
//        // Update payment status to refund requested
//        payment.setPaymentStatus(Payment.PaymentStatus.REFUND_REQUESTED);
//        paymentRepository.save(payment);
//
//        // TODO: Integrate with payment gateway for actual refund processing
//        // TODO: Send notification to admin about refund request
//    }

    // Get payment by member
    public List<PaymentDTO> getPaymentsByMemberId(Long memberId) {
        return paymentRepository.findByMemberMemberId(memberId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Get payment by transaction reference
    public PaymentDTO getPaymentByTransactionRef(String transactionRef) {
        Payment payment = paymentRepository.findByTransactionRef(transactionRef)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        return convertToDTO(payment);
    }

    private PaymentDTO convertToDTO(Payment payment) {
        PaymentDTO dto = new PaymentDTO();
        dto.setPaymentId(payment.getPaymentId());
        dto.setMemberId(payment.getMember().getMemberId());
        dto.setMemberName(payment.getMember().getUser().getUsername());
        dto.setAmount(payment.getAmount());
        dto.setMethod(payment.getMethod().name());
        dto.setTransactionRef(payment.getTransactionRef());
        dto.setPaymentStatus(payment.getPaymentStatus().name());
        dto.setPaymentDate(payment.getPaymentDate());
        dto.setUpdatedAt(payment.getUpdatedAt());
        return dto;
    }
}
