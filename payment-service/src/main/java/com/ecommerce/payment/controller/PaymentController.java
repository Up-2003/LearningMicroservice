package com.ecommerce.payment.controller;

import com.ecommerce.payment.dto.ApiResponse;
import com.ecommerce.payment.dto.PaymentRequest;
import com.ecommerce.payment.dto.PaymentResponse;
import com.ecommerce.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/process")
    public ResponseEntity<ApiResponse<PaymentResponse>> processPayment(@Valid @RequestBody PaymentRequest request) {
        PaymentResponse response = paymentService.processPayment(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Payment processed successfully", response));
    }

    /**
     * Endpoint to simulate Payment Gateway Outage / Downtime for testing Circuit Breaker!
     */
    @PostMapping("/simulate-outage")
    public ResponseEntity<ApiResponse<Map<String, Object>>> toggleOutage(@RequestParam("enabled") boolean enabled) {
        boolean status = paymentService.setSimulateOutage(enabled);
        return ResponseEntity.ok(ApiResponse.success(
                "Payment Gateway Outage Simulation updated",
                Map.of("outageSimulated", status, "message", status ? "Payment Service will now fail with 500 error" : "Payment Service is operational")
        ));
    }

    @GetMapping("/simulate-outage")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getOutageStatus() {
        boolean status = paymentService.isOutageSimulated();
        return ResponseEntity.ok(ApiResponse.success(
                "Payment Gateway Outage status",
                Map.of("outageSimulated", status)
        ));
    }
}
