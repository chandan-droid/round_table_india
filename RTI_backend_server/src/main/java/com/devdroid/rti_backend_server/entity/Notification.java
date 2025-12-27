package com.devdroid.rti_backend_server.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "notification", indexes = {
    @Index(name = "idx_notification_member_id", columnList = "member_id"),
    @Index(name = "idx_notification_event_id", columnList = "event_id"),
    @Index(name = "idx_notification_status", columnList = "status"),
    @Index(name = "idx_notification_sent_at", columnList = "sent_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notification_id")
    private Long notificationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(name = "title")
    private String title;

    @Column(name = "message", columnDefinition = "TEXT")
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", columnDefinition = "ENUM('SENT','DELIVERED','FAILED')")
    private NotificationStatus status = NotificationStatus.SENT;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id")
    private Event event;

    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_channel", columnDefinition = "ENUM('EMAIL','SMS','PUSH','IN_APP')")
    private DeliveryChannel deliveryChannel = DeliveryChannel.IN_APP;

    public enum NotificationStatus {
        SENT, DELIVERED, FAILED
    }

    public enum DeliveryChannel {
        EMAIL, SMS, PUSH, IN_APP
    }
}

