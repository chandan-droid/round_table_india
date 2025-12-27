package com.devdroid.rti_backend_server.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckInDTO {
    private Long checkinId;
    private Long eventId;
    private String eventName;
    private Long memberId;
    private String memberName;
    private Long guestId;
    private String guestName;
    private Long qrId;
    private LocalDateTime checkinTime;
    private String checkedBy;
}

