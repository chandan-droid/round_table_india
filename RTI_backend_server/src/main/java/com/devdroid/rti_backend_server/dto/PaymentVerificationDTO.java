package com.devdroid.rti_backend_server.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for manual payment verification
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentVerificationDTO {
    @NotNull(message = "Payment ID is required")
    private Long paymentId;

    @NotBlank(message = "Transaction reference is required")
    private String transactionRef;

    private String verificationCode;
    private String paymentProof; // URL or base64 encoded image
}

