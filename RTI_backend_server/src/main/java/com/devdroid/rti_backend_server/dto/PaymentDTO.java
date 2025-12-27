package com.devdroid.rti_backend_server.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDTO {
    private Long paymentId;
    private Long memberId;
    private String memberName;
    private BigDecimal amount;
    private String method;
    private String transactionRef;
    private String paymentStatus;
    private LocalDateTime paymentDate;
    private LocalDateTime updatedAt;
}

