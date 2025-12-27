package com.devdroid.rti_backend_server.service;

import com.devdroid.rti_backend_server.dto.*;
import com.devdroid.rti_backend_server.entity.*;
import com.devdroid.rti_backend_server.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final MemberRepository memberRepository;
    private final EventRepository eventRepository;

    // Send payment success notification with QR code (Step 3)
    public NotificationDTO sendPaymentSuccessNotification(Long memberId, String qrCode) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("Member not found"));

        Event event = member.getEvent();

        String message = String.format(
            "Registration confirmed for %s\n" +
            "Date: %s\n" +
            "Venue: %s\n" +
            "Your QR Code: %s\n" +
            "Please present this QR code at the event entry.",
            event.getEventName(),
            event.getStartDatetime(),
            event.getVenue(),
            qrCode
        );

        Notification notification = new Notification();
        notification.setMember(member);
        notification.setEvent(event);
        notification.setTitle("Event Registration Successful");
        notification.setMessage(message);
        notification.setStatus(Notification.NotificationStatus.SENT);
        notification.setDeliveryChannel(Notification.DeliveryChannel.EMAIL);
        notification.setSentAt(LocalDateTime.now());

        Notification saved = notificationRepository.save(notification);

        // TODO: Integrate with actual email service

        return convertToDTO(saved);
    }

    // Send custom notification
    public NotificationDTO sendNotification(NotificationCreateDTO dto) {
        Member member = memberRepository.findById(dto.getMemberId())
                .orElseThrow(() -> new RuntimeException("Member not found"));

        Notification notification = new Notification();
        notification.setMember(member);
        notification.setTitle(dto.getTitle());
        notification.setMessage(dto.getMessage());
        notification.setStatus(Notification.NotificationStatus.SENT);
        notification.setDeliveryChannel(
            dto.getDeliveryChannel() != null ?
            Notification.DeliveryChannel.valueOf(dto.getDeliveryChannel()) :
            Notification.DeliveryChannel.IN_APP
        );
        notification.setSentAt(LocalDateTime.now());

        if (dto.getEventId() != null) {
            Event event = eventRepository.findById(dto.getEventId())
                    .orElseThrow(() -> new RuntimeException("Event not found"));
            notification.setEvent(event);
        }

        Notification saved = notificationRepository.save(notification);
        return convertToDTO(saved);
    }

    // Get notifications for a member
    public java.util.List<NotificationDTO> getNotificationsByMemberId(Long memberId) {
        return notificationRepository.findByMemberMemberIdOrderBySentAtDesc(memberId).stream()
                .map(this::convertToDTO)
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Send notification to all members of an event (for Event Admin)
     */
    public void sendEventNotification(Long eventId, NotificationDTO dto, Long userId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        List<Member> members = memberRepository.findByEventEventId(eventId);

        for (Member member : members) {
            Notification notification = new Notification();
            notification.setMember(member);
            notification.setEvent(event);
            notification.setTitle(dto.getTitle());
            notification.setMessage(dto.getMessage());
            notification.setStatus(Notification.NotificationStatus.SENT);
            notification.setDeliveryChannel(
                dto.getDeliveryChannel() != null ?
                Notification.DeliveryChannel.valueOf(dto.getDeliveryChannel()) :
                Notification.DeliveryChannel.IN_APP
            );
            notification.setSentAt(LocalDateTime.now());

            notificationRepository.save(notification);
        }
    }

    /**
     * Get all notifications for an event (for Event Admin)
     */
    public java.util.List<NotificationDTO> getEventNotifications(Long eventId) {
        return notificationRepository.findByEvent_EventIdOrderBySentAtDesc(eventId).stream()
                .map(this::convertToDTO)
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Get notifications by user with pagination
     */
    public Page<NotificationDTO> getNotificationsByUserId(Long userId, Pageable pageable) {
        List<Member> userMembers = memberRepository.findByUserUserId(userId);
        List<Long> memberIds = userMembers.stream()
                .map(Member::getMemberId)
                .collect(java.util.stream.Collectors.toList());

        if (memberIds.isEmpty()) {
            return Page.empty(pageable);
        }

        Page<Notification> notifications = notificationRepository.findByMember_MemberIdInOrderBySentAtDesc(memberIds, pageable);
        return notifications.map(this::convertToDTO);
    }

    /**
     * Get notifications by member with ownership validation
     */
    public List<NotificationDTO> getNotificationsByMemberId(Long memberId, Long userId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("Member not found"));

        // Validate ownership
        if (!member.getUser().getUserId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        return notificationRepository.findByMemberMemberIdOrderBySentAtDesc(memberId).stream()
                .map(this::convertToDTO)
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Mark notification as read with ownership validation
     */
    @Transactional
    public void markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        // Validate ownership
        if (!notification.getMember().getUser().getUserId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        notification.setStatus(Notification.NotificationStatus.DELIVERED);
        notificationRepository.save(notification);
    }

    /**
     * Mark all notifications as read for a user
     */
    @Transactional
    public void markAllAsRead(Long userId) {
        List<Member> userMembers = memberRepository.findByUserUserId(userId);
        for (Member member : userMembers) {
            List<Notification> notifications = notificationRepository.findByMemberMemberIdOrderBySentAtDesc(member.getMemberId());
            for (Notification notification : notifications) {
                if (notification.getStatus() == Notification.NotificationStatus.SENT) {
                    notification.setStatus(Notification.NotificationStatus.DELIVERED);
                    notificationRepository.save(notification);
                }
            }
        }
    }

    /**
     * Delete notification with ownership validation
     */
    @Transactional
    public void deleteNotification(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        // Validate ownership
        if (!notification.getMember().getUser().getUserId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        notificationRepository.delete(notification);
    }

    /**
     * Get unread notification count for a user
     */
    public Long getUnreadCount(Long userId) {
        List<Member> userMembers = memberRepository.findByUserUserId(userId);
        long count = 0;
        for (Member member : userMembers) {
            count += notificationRepository.countByMember_MemberIdAndStatus(
                member.getMemberId(),
                Notification.NotificationStatus.SENT
            );
        }
        return count;
    }

    private NotificationDTO convertToDTO(Notification notification) {
        NotificationDTO dto = new NotificationDTO();
        dto.setNotificationId(notification.getNotificationId());
        dto.setMemberId(notification.getMember().getMemberId());
        dto.setMemberName(notification.getMember().getUser().getUsername());
        dto.setTitle(notification.getTitle());
        dto.setMessage(notification.getMessage());
        dto.setStatus(notification.getStatus().name());
        dto.setSentAt(notification.getSentAt());
        dto.setDeliveryChannel(notification.getDeliveryChannel().name());

        if (notification.getEvent() != null) {
            dto.setEventId(notification.getEvent().getEventId());
            dto.setEventName(notification.getEvent().getEventName());
        }

        return dto;
    }
}
