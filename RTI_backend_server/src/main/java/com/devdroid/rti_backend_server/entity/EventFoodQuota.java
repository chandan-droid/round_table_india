package com.devdroid.rti_backend_server.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "event_food_quota", indexes = {
    @Index(name = "idx_event_quota_event_id", columnList = "event_id"),
    @Index(name = "idx_event_quota_item_type_id", columnList = "item_type_id"),
    @Index(name = "idx_event_quota_category", columnList = "category")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventFoodQuota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "quota_id")
    private Long quotaId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_type_id")
    private FoodItemType itemType;

    @Column(name = "allowed_count")
    private Integer allowedCount = 1;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", columnDefinition = "ENUM('PRIMARY','GUEST','CHILD','VIP')")
    private QuotaCategory category = QuotaCategory.PRIMARY;

    @Column(name = "description")
    private String description;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public enum QuotaCategory {
        PRIMARY, GUEST, CHILD, VIP
    }
}

