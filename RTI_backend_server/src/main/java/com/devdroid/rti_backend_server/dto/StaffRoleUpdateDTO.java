package com.devdroid.rti_backend_server.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for updating staff role in event
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StaffRoleUpdateDTO {

    @NotNull(message = "Staff role is required")
    private String staffRole; // CHECKIN, FOOD_COUNTER, SECURITY, HELPDESK, OPERATIONS, OTHER

    private String remarks;
}

