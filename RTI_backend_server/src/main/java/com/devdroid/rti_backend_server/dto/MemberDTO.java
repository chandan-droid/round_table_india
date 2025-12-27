package com.devdroid.rti_backend_server.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MemberDTO {
    private Long memberId;
    private Long userId;
    private String username;
    private String email;
    private Long eventId;
    private String eventName;
    private String memberType;
    private LocalDateTime registrationDate;
    private String paymentStatus;
    private String qrCode;
    private Boolean checkedIn;
    private LocalDateTime checkinTime;
    private LocalDateTime updatedAt;
}

