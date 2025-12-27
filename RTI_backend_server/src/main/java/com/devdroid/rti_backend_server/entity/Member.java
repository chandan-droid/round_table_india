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
@Table(name = "member", indexes = {
    @Index(name = "idx_member_user_id", columnList = "user_id"),
    @Index(name = "idx_member_event_id", columnList = "event_id"),
    @Index(name = "idx_member_member_type", columnList = "member_type"),
    @Index(name = "idx_member_payment_status", columnList = "payment_status"),
    @Index(name = "idx_member_checked_in", columnList = "checked_in"),
    @Index(name = "idx_member_registration_date", columnList = "registration_date")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "member_id")
    private Long memberId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @Enumerated(EnumType.STRING)
    @Column(name = "member_type", columnDefinition = "ENUM('PRIMARY','GUEST','CHILD','VIP')")
    private MemberType memberType = MemberType.PRIMARY;

    @CreationTimestamp
    @Column(name = "registration_date", updatable = false)
    private LocalDateTime registrationDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", columnDefinition = "ENUM('PENDING','SUCCESS','FAILED')")
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(name = "qr_code")
    private String qrCode;

    @Column(name = "checked_in")
    private Boolean checkedIn = false;

    @Column(name = "checkin_time")
    private LocalDateTime checkinTime;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "member", cascade = CascadeType.ALL)
    private List<Guest> guests;

    @OneToMany(mappedBy = "member", cascade = CascadeType.ALL)
    private List<Payment> payments;

    @OneToMany(mappedBy = "member", cascade = CascadeType.ALL)
    private List<Notification> notifications;

    public enum MemberType {
        PRIMARY, GUEST, CHILD, VIP
    }

    public enum PaymentStatus {
        PENDING, SUCCESS, FAILED
    }
}

