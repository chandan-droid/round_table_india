package com.devdroid.rti_backend_server.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventCreateDTO {

    @NotBlank(message = "Event name is required")
    private String eventName;

    private String description;

    private String venue;

    @NotNull(message = "Start date and time is required")
    private LocalDateTime startDatetime;

    @NotNull(message = "End date and time is required")
    private LocalDateTime endDatetime;

    private Integer maxAttendees;
}

