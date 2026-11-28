package com.techlab.backend.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.techlab.backend.dto.OrderResponse;
import com.techlab.backend.service.OrderService;

/**
 * Historial de pedidos de un usuario.
 * El usuario solo se identifica por su id.
 */
@RestController
@RequestMapping("/api/usuarios")
public class UserOrderController {

    private final OrderService orderService;

    public UserOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/{userId}/pedidos")
    public List<OrderResponse> getOrdersByUser(@PathVariable Long userId) {
        return orderService.listByUserId(userId).stream()
                .map(OrderResponse::from)
                .toList();
    }
}
