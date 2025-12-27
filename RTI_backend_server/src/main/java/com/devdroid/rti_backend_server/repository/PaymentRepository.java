package com.devdroid.rti_backend_server.repository;

import com.devdroid.rti_backend_server.entity.Payment;
import com.devdroid.rti_backend_server.entity.Payment.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByMemberMemberId(Long memberId);
    List<Payment> findByPaymentStatus(PaymentStatus paymentStatus);
    Optional<Payment> findByTransactionRef(String transactionRef);
    List<Payment> findByPaymentDateBetween(LocalDateTime start, LocalDateTime end);

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.member.event.eventId = :eventId AND p.paymentStatus = 'SUCCESS'")
    Double getTotalRevenueByEventId(@Param("eventId") Long eventId);

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.member.event.eventId = :eventId AND p.paymentStatus = 'SUCCESS'")
    Double sumAmountByEvent_EventId(@Param("eventId") Long eventId);

    @Query("SELECT COUNT(p) FROM Payment p WHERE p.member.event.eventId = :eventId AND p.paymentStatus = 'PENDING'")
    Long countPendingPaymentsByEventId(@Param("eventId") Long eventId);
}
