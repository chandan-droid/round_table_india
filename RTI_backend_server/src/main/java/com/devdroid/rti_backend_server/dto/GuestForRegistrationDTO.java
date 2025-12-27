package com.devdroid.rti_backend_server.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GuestForRegistrationDTO {

    @NotBlank(message = "Guest name is required")
    private String name;

    private String relationship;

    private Integer age;

    private Integer allowedMeals;
}

