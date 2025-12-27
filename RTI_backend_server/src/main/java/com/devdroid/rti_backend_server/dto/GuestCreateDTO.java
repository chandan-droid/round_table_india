package com.devdroid.rti_backend_server.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GuestCreateDTO {

    @NotNull(message = "Main member ID is required")
    private Long mainMemberId;

    @NotBlank(message = "Guest name is required")
    private String name;

    private String relationship;

    private Integer age;

    private Integer allowedMeals;
}

