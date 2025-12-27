package com.devdroid.rti_backend_server.repository;

import com.devdroid.rti_backend_server.entity.CheckIn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CheckInRepository extends JpaRepository<CheckIn, Long> {
    List<CheckIn> findByEventEventId(Long eventId);
    List<CheckIn> findByMemberMemberId(Long memberId);
    List<CheckIn> findByGuestGuestId(Long guestId);
    List<CheckIn> findByEventEventIdAndCheckinTimeBetween(Long eventId, LocalDateTime start, LocalDateTime end);

    @Query("SELECT COUNT(c) FROM CheckIn c WHERE c.event.eventId = :eventId")
    Long countByEventId(@Param("eventId") Long eventId);

    Long countByEvent_EventId(Long eventId);
    Long countByEvent_EventIdAndMemberIsNotNull(Long eventId);
    Long countByEvent_EventIdAndGuestIsNotNull(Long eventId);
}
