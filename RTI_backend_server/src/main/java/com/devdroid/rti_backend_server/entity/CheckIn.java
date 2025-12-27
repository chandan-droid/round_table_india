package com.devdroid.rti_backend_server.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "check_in", indexes = {
    @Index(name = "idx_checkin_event_id", columnList = "event_id"),
    @Index(name = "idx_checkin_member_id", columnList = "member_id"),
    @Index(name = "idx_checkin_guest_id", columnList = "guest_id"),
    @Index(name = "idx_checkin_qr_id", columnList = "qr_id"),
    @Index(name = "idx_checkin_time", columnList = "checkin_time")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckIn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "checkin_id")
    private Long checkinId;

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
    @JoinColumn(name = "qr_id")
    private QrCode qrCode;

    @Column(name = "checkin_time")
    private LocalDateTime checkinTime;

    @Column(name = "checked_by", length = 100)
    private String checkedBy;
}

