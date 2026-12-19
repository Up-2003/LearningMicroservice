package com.ecommerce.payment.service.impl;

import com.ecommerce.payment.dto.PaymentRequest;
import com.ecommerce.payment.dto.PaymentResponse;
import com.ecommerce.payment.entity.Payment;
import com.ecommerce.payment.entity.PaymentStatus;
import com.ecommerce.payment.repository.PaymentRepository;
import com.ecommerce.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;

    // Simulation flag for testing Circuit Breaker failover
    private final AtomicBoolean simulateOutage = new AtomicBoolean(false);

    @Override
    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        log.info("Received payment processing request for Order: {}, Amount: ${}", request.getOrderNumber(), request.getAmount());

        // When outage simulation is enabled or external gateway down
        if (simulateOutage.get()) {
            log.error("💥 [SIMULATED PAYMENT OUTAGE] Payment Gateway network timeout / 503 Service Unavailable for Order: {}",
                    request.getOrderNumber());
            throw new RuntimeException("Payment Gateway connection timeout / 503 Service Unavailable. Payment failed!");
        }

        String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Payment payment = Payment.builder()
                .transactionId(transactionId)
                .orderNumber(request.getOrderNumber())
                .userId(request.getUserId())
                .amount(request.getAmount())
                .paymentMethod(request.getPaymentMethod())
                .status(PaymentStatus.SUCCESS)
                .build();

        Payment saved = paymentRepository.save(payment);
        log.info("Payment SUCCESS: Transaction ID: {}, Order: {}", saved.getTransactionId(), saved.getOrderNumber());

        return PaymentResponse.builder()
                .transactionId(saved.getTransactionId())
                .orderNumber(saved.getOrderNumber())
                .status(saved.getStatus())
                .amount(saved.getAmount())
                .message("Payment charged successfully via " + saved.getPaymentMethod())
                .timestamp(LocalDateTime.now())
                .build();
    }

    @Override
    public boolean setSimulateOutage(boolean enabled) {
        simulateOutage.set(enabled);
        log.warn("Payment Gateway Outage Simulation set to: {}", enabled);
        return enabled;
    }

    @Override
    public boolean isOutageSimulated() {
        return simulateOutage.get();
    }
}
