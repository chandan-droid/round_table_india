package com.devdroid.rti_backend_server.repository;

import com.devdroid.rti_backend_server.entity.Member;
import com.devdroid.rti_backend_server.entity.Member.MemberType;
import com.devdroid.rti_backend_server.entity.Member.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {
    List<Member> findByEventEventId(Long eventId);
    List<Member> findByUserUserId(Long userId);
    Optional<Member> findByUserUserIdAndEventEventId(Long userId, Long eventId);
    List<Member> findByPaymentStatus(PaymentStatus paymentStatus);

    @Query("SELECT m FROM Member m WHERE m.event.eventId = :eventId AND m.paymentStatus = :paymentStatus")
    List<Member> findByEventEventIdAndPaymentStatus(@Param("eventId") Long eventId, @Param("paymentStatus") PaymentStatus paymentStatus);

    @Query("SELECT m FROM Member m WHERE m.event.eventId = :eventId AND m.checkedIn = :checkedIn")
    List<Member> findByEventEventIdAndCheckedIn(@Param("eventId") Long eventId, @Param("checkedIn") Boolean checkedIn);

    @Query("SELECT m FROM Member m WHERE m.event.eventId = :eventId AND m.memberType = :memberType")
    List<Member> findByEventEventIdAndMemberType(@Param("eventId") Long eventId, @Param("memberType") MemberType memberType);

    Optional<Member> findByQrCode(String qrCode);

    @Query("SELECT COUNT(m) FROM Member m WHERE m.event.eventId = :eventId")
    Long countByEventId(@Param("eventId") Long eventId);

    Long countByEvent_EventId(Long eventId);

    @Query("SELECT COUNT(m) FROM Member m WHERE m.event.eventId = :eventId AND m.paymentStatus = :status")
    Long countByEvent_EventIdAndPaymentStatus(@Param("eventId") Long eventId, @Param("status") String status);

    @Query("SELECT COUNT(m) FROM Member m WHERE m.event.eventId = :eventId AND m.checkedIn = true")
    Long countCheckedInByEventId(@Param("eventId") Long eventId);

    @Query("SELECT SUM(p.amount) FROM Payment p JOIN p.member m WHERE m.event.eventId = :eventId AND p.paymentStatus = 'SUCCESS'")
    Double getTotalRevenueByEventId(@Param("eventId") Long eventId);
}
