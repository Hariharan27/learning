package com.inventory.orderservice.entity;

public enum OrderStatus {
    PENDING,
    CONFIRMED,
    PROCESSING,
    SHIPPED,
    DELIVERED,
    CANCELLED,
    REFUNDED,
    PARTIALLY_SHIPPED,
    BACKORDERED,
    ON_HOLD
} 