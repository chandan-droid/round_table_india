package com.devdroid.rti_backend_server.repository;

import com.devdroid.rti_backend_server.entity.Feedback;
import com.devdroid.rti_backend_server.entity.Feedback.FeedbackCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    List<Feedback> findByEventEventId(Long eventId);

    List<Feedback> findByEvent_EventId(Long eventId);

    List<Feedback> findByUserUserId(Long userId);
    List<Feedback> findByMemberMemberId(Long memberId);
    List<Feedback> findByEventEventIdAndCategory(Long eventId, FeedbackCategory category);

    @Query("SELECT AVG(f.rating) FROM Feedback f WHERE f.event.eventId = :eventId")
    Double getAverageRatingByEventId(@Param("eventId") Long eventId);
}
