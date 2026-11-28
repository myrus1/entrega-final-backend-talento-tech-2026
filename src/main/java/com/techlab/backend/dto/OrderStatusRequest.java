package com.techlab.backend.dto;

import com.techlab.backend.model.OrderStatus;

import jakarta.validation.constraints.NotNull;

/**
 * Datos para cambiar el estado de un pedido.
 */
public record OrderStatusRequest(
        @NotNull(message = "El estado es obligatorio")
        OrderStatus status) {
}
