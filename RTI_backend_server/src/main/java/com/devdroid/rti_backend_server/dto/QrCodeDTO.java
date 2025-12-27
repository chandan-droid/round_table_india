package com.devdroid.rti_backend_server.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QrCodeDTO {
    private Long qrId;
    private Long referenceId;
    private String referenceType;
    private String qrValue;
    private Boolean isActive;
    private LocalDateTime createdAt;
}

