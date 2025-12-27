package com.devdroid.rti_backend_server.repository;

import com.devdroid.rti_backend_server.entity.EventStaff;
import com.devdroid.rti_backend_server.entity.StaffStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EventStaffRepository extends JpaRepository<EventStaff, Long> {

    Optional<EventStaff> findByEvent_EventIdAndStaff_UserId(
        Long eventId,
        Long staffUserId
    );

    List<EventStaff> findByEvent_EventIdAndStatus(
        Long eventId,
        StaffStatus status
    );

    List<EventStaff> findByEvent_EventId(Long eventId);

    boolean existsByEvent_EventIdAndStaff_UserId(
        Long eventId,
        Long staffUserId
    );
}
