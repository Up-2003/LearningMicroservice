package com.ecommerce.cart.consumer;

import com.ecommerce.cart.event.OrderPlacedEvent;
import com.ecommerce.cart.service.CartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderPlacedConsumer {

    private final CartService cartService;

    @KafkaListener(topics = "order-placed-topic", groupId = "cart-service-group", containerFactory = "kafkaListenerContainerFactory")
    public void handleOrderPlaced(OrderPlacedEvent event) {
        log.info("Kafka Consumer received [OrderPlacedEvent] for User ID: {}, Order: {}",
                event.getUserId(), event.getOrderNumber());

        try {
            cartService.clearCart(event.getUserId());
            log.info("Successfully cleared shopping cart for User ID: {} following order placement.", event.getUserId());
        } catch (Exception e) {
            log.error("Failed to clear cart for User ID: {} on Order: {}", event.getUserId(), event.getOrderNumber(), e);
        }
    }
}
