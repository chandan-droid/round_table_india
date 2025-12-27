package com.devdroid.rti_backend_server.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FoodScanRequestDTO {

    @NotBlank(message = "QR code value is required")
    private String qrValue;

    @NotNull(message = "Event ID is required")
    private Long eventId;

    @NotNull(message = "Item type ID is required")
    private Long itemTypeId;
}

