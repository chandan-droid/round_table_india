package com.devdroid.rti_backend_server.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventFoodQuotaDTO {
    private Long quotaId;
    private Long eventId;
    private String eventName;
    private Long itemTypeId;
    private String itemTypeName;
    private Integer allowedCount;
    private String category;
    private String description;
    private LocalDateTime createdAt;
}

