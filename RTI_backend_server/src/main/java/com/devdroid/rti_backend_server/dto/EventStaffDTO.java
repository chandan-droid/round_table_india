package com.devdroid.rti_backend_server.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for Event Staff details
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventStaffDTO {

    private Long eventStaffId;
    private Long eventId;
    private String eventName;

    // Staff user details
    private Long staffUserId;
    private String staffUsername;
    private String staffEmail;
    private String staffPhoneNumber;

    // Assignment details
    private String staffRole;
    private String status;
    private String remarks;

    // Assigned by details
    private Long assignedByUserId;
    private String assignedByUsername;
    private LocalDateTime assignedAt;
}
