package com.ecommerce.product.consumer;

import com.ecommerce.product.event.OrderItemEvent;
import com.ecommerce.product.event.OrderPlacedEvent;
import com.ecommerce.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.CacheManager;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderPlacedConsumer {

    private final ProductService productService;
    private final CacheManager cacheManager;

    @KafkaListener(topics = "order-placed-topic", groupId = "product-service-group", containerFactory = "kafkaListenerContainerFactory")
    public void handleOrderPlaced(OrderPlacedEvent event) {
        log.info("Kafka Consumer received [OrderPlacedEvent] for Order: {}", event.getOrderNumber());

        if (event.getItems() == null || event.getItems().isEmpty()) {
            log.warn("Order {} has no items to process.", event.getOrderNumber());
            return;
        }

        for (OrderItemEvent item : event.getItems()) {
            try {
                boolean updated = productService.checkAndUpdateStock(item.getProductId(), item.getQuantity());
                if (updated) {
                    log.info("Deducted stock for Product ID: {} by quantity: {} for Order: {}",
                            item.getProductId(), item.getQuantity(), event.getOrderNumber());
                } else {
                    log.error("Insufficient stock or product not found for Product ID: {} on Order: {}",
                            item.getProductId(), event.getOrderNumber());
                }
            } catch (Exception e) {
                log.error("Failed to update stock for Product ID: {} on Order: {}", item.getProductId(), event.getOrderNumber(), e);
            }
        }

        // Invalidate Product Redis Caches so latest stock is reflected instantly
        try {
            var productCache = cacheManager.getCache("products");
            if (productCache != null) {
                productCache.clear();
                log.info("Evicted 'products' Redis cache following order placement.");
            }
        } catch (Exception e) {
            log.warn("Could not evict Redis cache: {}", e.getMessage());
        }
    }
}
