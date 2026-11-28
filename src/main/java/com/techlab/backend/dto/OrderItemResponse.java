package com.techlab.backend.dto;

import com.techlab.backend.model.OrderItem;

/**
 * Datos que devuelve la API para cada línea de un pedido.
 */
public record OrderItemResponse(
        Long productId,
        String productName,
        int quantity,
        double unitPrice,
        double subtotal) {

    public static OrderItemResponse from(OrderItem item) {
        return new OrderItemResponse(
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getSubtotal());
    }
}
