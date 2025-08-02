package com.inventory.inventoryservice.entity;

public enum TransactionType {
    INBOUND,
    OUTBOUND,
    SALE,
    RETURN,
    RESERVE,
    RELEASE_RESERVATION,
    ADJUSTMENT_INCREASE,
    ADJUSTMENT_DECREASE,
    TRANSFER_IN,
    TRANSFER_OUT,
    DAMAGE,
    EXPIRY,
    AUDIT_CORRECTION,
    INITIAL_STOCK
} 