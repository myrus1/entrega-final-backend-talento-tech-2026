package com.techlab.backend.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.techlab.backend.model.Order;
import com.techlab.backend.model.OrderStatus;

/**
 * Datos que devuelve la API para representar un pedido completo.
 */
public record OrderResponse(
        Long id,
        Long userId,
        OrderStatus status,
        LocalDateTime createdAt,
        double total,
        List<OrderItemResponse> items) {

    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getUserId(),
                order.getStatus(),
                order.getCreatedAt(),
                order.getTotal(),
                order.getItems().stream()
                        .map(OrderItemResponse::from)
                        .toList());
    }
}
