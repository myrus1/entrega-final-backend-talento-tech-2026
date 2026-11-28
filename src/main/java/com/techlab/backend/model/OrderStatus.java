package com.techlab.backend.model;

/**
 * Estados posibles de un pedido.
 */
public enum OrderStatus {
    PENDING,
    CONFIRMED,
    SHIPPED,
    DELIVERED,
    CANCELLED
}
