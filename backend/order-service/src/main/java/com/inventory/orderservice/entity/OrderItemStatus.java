package com.inventory.orderservice.entity;

public enum OrderItemStatus {
    PENDING,
    ALLOCATED,
    PARTIALLY_SHIPPED,
    SHIPPED,
    DELIVERED,
    CANCELLED,
    BACKORDERED,
    REFUNDED
} 