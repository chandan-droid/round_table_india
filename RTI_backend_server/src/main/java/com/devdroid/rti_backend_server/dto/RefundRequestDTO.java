package com.devdroid.rti_backend_server.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for refund requests
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RefundRequestDTO {
    private String reason;
    private String bankAccountNumber;
    private String bankIfscCode;
    private String accountHolderName;
}

