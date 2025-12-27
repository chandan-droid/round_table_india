package com.devdroid.rti_backend_server.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GuestDTO {
    private Long guestId;
    private Long mainMemberId;
    private String name;
    private String relationship;
    private Integer age;
    private String qrCode;
    private Boolean checkedIn;
    private LocalDateTime checkinTime;
    private Integer allowedMeals;
    private Integer consumedMeals;
}

