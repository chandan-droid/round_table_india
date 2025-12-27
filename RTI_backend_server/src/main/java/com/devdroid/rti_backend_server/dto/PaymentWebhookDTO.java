package com.devdroid.rti_backend_server.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for payment webhook callbacks from payment gateway
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentWebhookDTO {
    private String transactionId;
    private String transactionRef;
    private String status; // SUCCESS, FAILED, PENDING
    private Double amount;
    private String currency;
    private String paymentMethod;
    private Long memberId;
    private String gatewayResponse;
    private String signature; // For webhook verification
}
