package com.devdroid.rti_backend_server.repository;

import com.devdroid.rti_backend_server.entity.Notification;
import com.devdroid.rti_backend_server.entity.Notification.NotificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByMemberMemberId(Long memberId);
    List<Notification> findByEventEventId(Long eventId);
    List<Notification> findByStatus(NotificationStatus status);
    List<Notification> findByMemberMemberIdOrderBySentAtDesc(Long memberId);
    List<Notification> findByEvent_EventIdOrderBySentAtDesc(Long eventId);

    // Pagination support
    Page<Notification> findByMember_MemberIdInOrderBySentAtDesc(List<Long> memberIds, Pageable pageable);

    // Count unread notifications
    Long countByMember_MemberIdAndStatus(Long memberId, NotificationStatus status);
}