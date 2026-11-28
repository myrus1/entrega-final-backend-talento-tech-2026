package com.techlab.backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Producto y cantidad que el cliente quiere comprar.
 */
public record OrderItemRequest(
        @NotNull(message = "El producto es obligatorio")
        Long productId,

        @Positive(message = "La cantidad debe ser mayor a cero")
        int quantity) {
}
