package com.devdroid.rti_backend_server.repository;

import com.devdroid.rti_backend_server.entity.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findByEventNameContaining(String eventName);

    @Query("SELECT e FROM Event e WHERE e.startDatetime >= :now ORDER BY e.startDatetime ASC")
    List<Event> findUpcomingEvents(LocalDateTime now);

    @Query("SELECT e FROM Event e WHERE e.endDatetime < :now ORDER BY e.startDatetime DESC")
    List<Event> findPastEvents(LocalDateTime now);

    @Query("SELECT e FROM Event e WHERE e.startDatetime <= :now AND e.endDatetime >= :now")
    List<Event> findActiveEvents(LocalDateTime now);

    // Find events by creator
    List<Event> findByCreatedBy_UserId(Long userId);

    // Find events by status
    List<Event> findByStatus(Event.EventStatus status);

    // Pagination support
    Page<Event> findByStartDatetimeAfterAndStatus(LocalDateTime dateTime, Event.EventStatus status, Pageable pageable);
    Page<Event> findByStatus(Event.EventStatus status, Pageable pageable);

    // Search functionality
    @Query("SELECT e FROM Event e WHERE LOWER(e.eventName) LIKE LOWER(CONCAT('%', :name, '%')) OR LOWER(e.venue) LIKE LOWER(CONCAT('%', :venue, '%'))")
    Page<Event> searchByEventNameOrVenueContainingIgnoreCase(@Param("name") String name, @Param("venue") String venue, Pageable pageable);
}
