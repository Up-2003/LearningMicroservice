package com.ecommerce.order.client;

import com.ecommerce.order.dto.PaymentClientRequest;
import com.ecommerce.order.dto.PaymentClientResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentClient {

    private final RestTemplate restTemplate;

    @Value("${services.payment.url:http://localhost:8086}")
    private String paymentServiceUrl;

    /**
     * Calls external Payment Service protected by Resilience4j Circuit Breaker.
     * If Payment Service fails or response times out exceeding failure threshold,
     * the circuit trips to OPEN state and immediately invokes processPaymentFallback.
     */
    @CircuitBreaker(name = "paymentService", fallbackMethod = "processPaymentFallback")
    @Retry(name = "paymentService")
    public PaymentClientResponse processPayment(PaymentClientRequest request) {
        log.info("Calling Payment Service [http://localhost:8086/api/payments/process] for Order: {}", request.getOrderNumber());

        String url = paymentServiceUrl + "/api/payments/process";
        HttpEntity<PaymentClientRequest> entity = new HttpEntity<>(request);

        ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                new ParameterizedTypeReference<Map<String, Object>>() {}
        );

        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            @SuppressWarnings("unchecked")
            Map<String, Object> data = (Map<String, Object>) response.getBody().get("data");
            if (data != null) {
                return PaymentClientResponse.builder()
                        .transactionId((String) data.get("transactionId"))
                        .orderNumber((String) data.get("orderNumber"))
                        .status((String) data.get("status"))
                        .message((String) data.get("message"))
                        .timestamp(LocalDateTime.now())
                        .build();
            }
        }

        throw new RuntimeException("Unexpected empty response from Payment Service");
    }

    /**
     * Fallback Method executed when:
     * 1. Payment Service is completely down (Connection Refused / 503 Service Unavailable).
     * 2. Circuit Breaker is in OPEN state (Fail-Fast without calling network).
     * 3. Network timeout occurs.
     */
    public PaymentClientResponse processPaymentFallback(PaymentClientRequest request, Throwable t) {
        log.warn("🛡️ [CIRCUIT BREAKER TRIGGERED] Payment Service call failed or Circuit is OPEN! Exception: [{} - {}]. Executing fallback for Order: {}",
                t.getClass().getSimpleName(), t.getMessage(), request.getOrderNumber());

        return PaymentClientResponse.builder()
                .transactionId("PENDING-CIRCUIT-TRIPPED")
                .orderNumber(request.getOrderNumber())
                .status("PENDING_CIRCUIT_OPEN")
                .amount(request.getAmount())
                .message("Payment Service is currently unavailable. Order safely accepted with PENDING PAYMENT. You can retry payment or use Cash on Delivery.")
                .timestamp(LocalDateTime.now())
                .build();
    }
}
