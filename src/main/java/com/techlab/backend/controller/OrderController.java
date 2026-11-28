package com.techlab.backend.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.techlab.backend.dto.OrderRequest;
import com.techlab.backend.dto.OrderResponse;
import com.techlab.backend.dto.OrderStatusRequest;
import com.techlab.backend.model.Order;
import com.techlab.backend.service.OrderService;

import jakarta.validation.Valid;

/**
 * Endpoints REST de pedidos.
 */
@RestController
@RequestMapping("/api/pedidos")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Crear un pedido -> 201 Created con la ubicación del recurso
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request) {
        Order saved = orderService.createOrder(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(saved.getId())
                .toUri();

        return ResponseEntity.created(location).body(OrderResponse.from(saved));
    }

    // Listar todos los pedidos
    @GetMapping
    public List<OrderResponse> getAllOrders() {
        return orderService.listAll().stream()
                .map(OrderResponse::from)
                .toList();
    }

    // Buscar un pedido por id
    @GetMapping("/{id}")
    public OrderResponse getOrderById(@PathVariable Long id) {
        return OrderResponse.from(orderService.getOrderById(id));
    }

    // Cambiar el estado de un pedido
    @PatchMapping("/{id}/estado")
    public OrderResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody OrderStatusRequest request) {
        return OrderResponse.from(orderService.updateStatus(id, request.status()));
    }
}
