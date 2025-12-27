package com.devdroid.rti_backend_server.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventStatsDTO {
    private Long eventId;
    private String eventName;
    private Long totalRegistrations;
    private Long totalCheckIns;
    private Long totalGuests;
    private Long totalRevenue;
    private Integer checkInPercentage;
}
