package com.devdroid.rti_backend_server.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "guest", indexes = {
    @Index(name = "idx_guest_main_member_id", columnList = "main_member_id"),
    @Index(name = "idx_guest_checked_in", columnList = "checked_in"),
    @Index(name = "idx_guest_age", columnList = "age")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Guest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "guest_id")
    private Long guestId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "main_member_id", nullable = false)
    private Member member;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "relationship", length = 50)
    private String relationship;

    @Column(name = "age")
    private Integer age;

    @Column(name = "qr_code")
    private String qrCode;

    @Column(name = "checked_in")
    private Boolean checkedIn = false;

    @Column(name = "checkin_time")
    private LocalDateTime checkinTime;

    @Column(name = "allowed_meals")
    private Integer allowedMeals = 1;

    @Column(name = "consumed_meals")
    private Integer consumedMeals = 0;
}

