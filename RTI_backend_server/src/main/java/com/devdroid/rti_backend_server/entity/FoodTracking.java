package com.devdroid.rti_backend_server.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "food_tracking", indexes = {
    @Index(name = "idx_foodtrack_event_id", columnList = "event_id"),
    @Index(name = "idx_foodtrack_member_id", columnList = "member_id"),
    @Index(name = "idx_foodtrack_guest_id", columnList = "guest_id"),
    @Index(name = "idx_foodtrack_quota_id", columnList = "quota_id"),
    @Index(name = "idx_foodtrack_item_type_id", columnList = "item_type_id"),
    @Index(name = "idx_foodtrack_last_scanned_time", columnList = "last_scanned_time")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FoodTracking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tracking_id")
    private Long trackingId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "guest_id")
    private Guest guest;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quota_id")
    private EventFoodQuota quota;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_type_id")
    private FoodItemType itemType;

    @Column(name = "allowed_count")
    private Integer allowedCount = 1;

    @Column(name = "consumed_count")
    private Integer consumedCount = 0;

    @Column(name = "last_scanned_time")
    private LocalDateTime lastScannedTime;
}

