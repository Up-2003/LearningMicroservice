package com.ecommerce.order.entity;

public enum OrderStatus {
    PENDING,
    CONFIRMED,
    PENDING_PAYMENT,
    PAYMENT_FAILED,
    SHIPPED,
    DELIVERED,
    CANCELLED
}
