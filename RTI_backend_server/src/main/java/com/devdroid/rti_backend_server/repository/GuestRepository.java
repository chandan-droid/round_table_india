package com.devdroid.rti_backend_server.repository;

import com.devdroid.rti_backend_server.entity.Guest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GuestRepository extends JpaRepository<Guest, Long> {
    List<Guest> findByMemberMemberId(Long memberId);
    Optional<Guest> findByQrCode(String qrCode);

    @Query("SELECT g FROM Guest g WHERE g.member.memberId = :memberId AND g.checkedIn = :checkedIn")
    List<Guest> findByMemberMemberIdAndCheckedIn(@Param("memberId") Long memberId, @Param("checkedIn") Boolean checkedIn);

    @Query("SELECT COUNT(g) FROM Guest g WHERE g.member.event.eventId = :eventId")
    Long countByEventId(@Param("eventId") Long eventId);

    @Query("SELECT COUNT(g) FROM Guest g WHERE g.member.event.eventId = :eventId AND g.checkedIn = true")
    Long countCheckedInByEventId(@Param("eventId") Long eventId);
}
