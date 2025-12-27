package com.devdroid.rti_backend_server.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "event", indexes = {
    @Index(name = "idx_event_name", columnList = "event_name"),
    @Index(name = "idx_event_start_datetime", columnList = "start_datetime"),
    @Index(name = "idx_event_end_datetime", columnList = "end_datetime"),
    @Index(name = "idx_event_status", columnList = "status"),
    @Index(name = "idx_event_created_at", columnList = "created_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "event_id")
    private Long eventId;

    @Column(name = "event_name", nullable = false)
    private String eventName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "venue")
    private String venue;

    @Column(name = "start_datetime", nullable = false)
    private LocalDateTime startDatetime;

    @Column(name = "end_datetime", nullable = false)
    private LocalDateTime endDatetime;

    @Column(name = "max_attendees")
    private Integer maxAttendees;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private EventStatus status = EventStatus.DRAFT;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL)
    private List<Member> members;

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL)
    private List<CheckIn> checkIns;

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL)
    private List<EventFoodQuota> foodQuotas;

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL)
    private List<PriceRule> priceRules;

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL)
    private List<EventStaff> eventStaff;

    public enum EventStatus {
        DRAFT, PENDING_APPROVAL, APPROVED, REJECTED, LIVE, CANCELLED, COMPLETED
    }
}
