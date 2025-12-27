package com.devdroid.rti_backend_server.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FoodTrackingDTO {
    private Long trackingId;
    private Long eventId;
    private Long memberId;
    private String memberName;
    private Long guestId;
    private String guestName;
    private Long quotaId;
    private Long itemTypeId;
    private String itemTypeName;
    private Integer allowedCount;
    private Integer consumedCount;
    private LocalDateTime lastScannedTime;
}

