package com.ecommerce.notification.consumer;

import com.ecommerce.notification.entity.NotificationChannel;
import com.ecommerce.notification.entity.NotificationType;
import com.ecommerce.notification.event.OrderPlacedEvent;
import com.ecommerce.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderNotificationConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "order-placed-topic", groupId = "notification-service-group", containerFactory = "kafkaListenerContainerFactory")
    public void handleOrderPlacedNotification(OrderPlacedEvent event) {
        log.info("Kafka Consumer received [OrderPlacedEvent] in Notification Service for Order: {}", event.getOrderNumber());

        int itemCount = event.getItems() != null ? event.getItems().size() : 0;
        String title = "Order Confirmed: #" + event.getOrderNumber();
        String message = String.format(
                "Thank you for shopping with us! Your order #%s totaling $%.2f (%d item(s)) has been confirmed. Shipping to: %s via %s.",
                event.getOrderNumber(),
                event.getTotalAmount(),
                itemCount,
                event.getShippingAddress(),
                event.getPaymentMethod()
        );

        try {
            notificationService.sendNotification(
                    event.getUserId(),
                    title,
                    message,
                    NotificationType.ORDER_CONFIRMED,
                    NotificationChannel.IN_APP,
                    event.getOrderNumber()
            );
            log.info("Successfully created and dispatched order notification for User ID: {}, Order: {}",
                    event.getUserId(), event.getOrderNumber());
        } catch (Exception e) {
            log.error("Failed to process order notification for User ID: {}, Order: {}",
                    event.getUserId(), event.getOrderNumber(), e);
        }
    }
}
