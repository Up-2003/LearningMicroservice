package com.ecommerce.order.service.impl;

import com.ecommerce.order.client.PaymentClient;
import com.ecommerce.order.config.KafkaProducerConfig;
import com.ecommerce.order.dto.*;
import com.ecommerce.order.entity.Order;
import com.ecommerce.order.entity.OrderItem;
import com.ecommerce.order.entity.OrderStatus;
import com.ecommerce.order.event.OrderItemEvent;
import com.ecommerce.order.event.OrderPlacedEvent;
import com.ecommerce.order.repository.OrderRepository;
import com.ecommerce.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate;
    private final PaymentClient paymentClient;

    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomSuffix = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        String orderNumber = "ORD-" + timestamp + "-" + randomSuffix;

        BigDecimal totalAmount = request.getItems().stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = Order.builder()
                .orderNumber(orderNumber)
                .userId(request.getUserId())
                .totalAmount(totalAmount)
                .status(OrderStatus.PENDING)
                .shippingAddress(request.getShippingAddress())
                .shippingCity(request.getShippingCity())
                .shippingZip(request.getShippingZip())
                .paymentMethod(request.getPaymentMethod())
                .items(new ArrayList<>())
                .build();

        List<OrderItemEvent> eventItems = new ArrayList<>();

        for (var itemReq : request.getItems()) {
            OrderItem item = OrderItem.builder()
                    .order(order)
                    .productId(itemReq.getProductId())
                    .productName(itemReq.getProductName())
                    .price(itemReq.getPrice())
                    .quantity(itemReq.getQuantity())
                    .imageUrl(itemReq.getImageUrl())
                    .build();
            order.getItems().add(item);

            eventItems.add(OrderItemEvent.builder()
                    .productId(itemReq.getProductId())
                    .productName(itemReq.getProductName())
                    .price(itemReq.getPrice())
                    .quantity(itemReq.getQuantity())
                    .build());
        }

        // Call Payment Service wrapped with Resilience4j Circuit Breaker
        PaymentClientRequest paymentRequest = PaymentClientRequest.builder()
                .orderNumber(orderNumber)
                .userId(request.getUserId())
                .amount(totalAmount)
                .paymentMethod(request.getPaymentMethod())
                .build();

        PaymentClientResponse paymentResponse = paymentClient.processPayment(paymentRequest);

        if ("PENDING_CIRCUIT_OPEN".equals(paymentResponse.getStatus())) {
            // Circuit Breaker was triggered or Payment Gateway is down
            order.setStatus(OrderStatus.PENDING_PAYMENT);
            order.setPaymentStatus("PENDING_CIRCUIT_OPEN");
            order.setPaymentMessage(paymentResponse.getMessage());
            log.warn("🛡️ Order [{}] accepted with status PENDING_PAYMENT due to Circuit Breaker Fallback.", orderNumber);
        } else {
            // Payment succeeded normally
            order.setStatus(OrderStatus.CONFIRMED);
            order.setPaymentStatus("PAID");
            order.setPaymentMessage(paymentResponse.getMessage() != null ? paymentResponse.getMessage() : "Payment processed successfully");
            log.info("Payment succeeded for Order [{}]. Status: CONFIRMED", orderNumber);
        }

        Order savedOrder = orderRepository.save(order);
        log.info("Order saved to database: id={}, orderNumber={}, status={}",
                savedOrder.getId(), savedOrder.getOrderNumber(), savedOrder.getStatus());

        // Publish OrderPlacedEvent to Kafka for inventory deduction and cart clearing
        OrderPlacedEvent event = OrderPlacedEvent.builder()
                .orderId(savedOrder.getId())
                .orderNumber(savedOrder.getOrderNumber())
                .userId(savedOrder.getUserId())
                .totalAmount(savedOrder.getTotalAmount())
                .shippingAddress(savedOrder.getShippingAddress())
                .paymentMethod(savedOrder.getPaymentMethod())
                .items(eventItems)
                .timestamp(LocalDateTime.now())
                .build();

        try {
            kafkaTemplate.send(KafkaProducerConfig.ORDER_PLACED_TOPIC, savedOrder.getOrderNumber(), event)
                    .whenComplete((result, ex) -> {
                        if (ex == null) {
                            log.info("Kafka Event [OrderPlacedEvent] successfully produced for order: {}", savedOrder.getOrderNumber());
                        } else {
                            log.error("Failed to produce Kafka Event for order: {}", savedOrder.getOrderNumber(), ex);
                        }
                    });
        } catch (Exception e) {
            log.error("Error dispatching Kafka event for order {}", savedOrder.getOrderNumber(), e);
        }

        return mapToOrderResponse(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with id: " + id));
        return mapToOrderResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::mapToOrderResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(Long id, UpdateOrderStatusRequest request) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with id: " + id));

        order.setStatus(request.getStatus());
        Order updated = orderRepository.save(order);
        return mapToOrderResponse(updated);
    }

    private OrderResponse mapToOrderResponse(Order order) {
        List<OrderItemResponse> itemResponses = order.getItems().stream()
                .map(item -> OrderItemResponse.builder()
                        .id(item.getId())
                        .productId(item.getProductId())
                        .productName(item.getProductName())
                        .price(item.getPrice())
                        .quantity(item.getQuantity())
                        .subtotal(item.getSubtotal())
                        .imageUrl(item.getImageUrl())
                        .build())
                .collect(Collectors.toList());

        return OrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .userId(order.getUserId())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .shippingAddress(order.getShippingAddress())
                .shippingCity(order.getShippingCity())
                .shippingZip(order.getShippingZip())
                .paymentMethod(order.getPaymentMethod())
                .paymentStatus(order.getPaymentStatus())
                .paymentMessage(order.getPaymentMessage())
                .items(itemResponses)
                .createdAt(order.getCreatedAt())
                .build();
    }
}
