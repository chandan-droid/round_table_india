package com.devdroid.rti_backend_server.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeviceLogDTO {
    private Long logId;
    private String deviceId;
    private String deviceName;
    private Long staffId;
    private String staffUsername;
    private Long eventId;
    private String eventName;
    private String actionType;
    private String description;
    private Boolean successStatus;
    private LocalDateTime timestamp;
}

