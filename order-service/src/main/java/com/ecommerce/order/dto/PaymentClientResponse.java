package com.ecommerce.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentClientResponse {
    private String transactionId;
    private String orderNumber;
    private String status; // SUCCESS, FAILED, PENDING_CIRCUIT_OPEN
    private BigDecimal amount;
    private String message;
    private LocalDateTime timestamp;
}
