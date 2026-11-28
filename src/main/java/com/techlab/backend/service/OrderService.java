package com.techlab.backend.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.techlab.backend.dto.OrderItemRequest;
import com.techlab.backend.dto.OrderRequest;
import com.techlab.backend.exception.OrderNotFoundException;
import com.techlab.backend.exception.ProductNotFoundException;
import com.techlab.backend.exception.StockInsufficientException;
import com.techlab.backend.model.Order;
import com.techlab.backend.model.OrderItem;
import com.techlab.backend.model.OrderStatus;
import com.techlab.backend.model.Product;
import com.techlab.backend.repository.OrderRepository;
import com.techlab.backend.repository.ProductRepository;

/**
 * Lógica de negocio de los pedidos.
 * Valida el stock, lo descuenta y calcula los totales dentro de una transacción.
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public Order createOrder(OrderRequest request) {

        validateRequest(request);

        Order order = new Order(request.userId());
        double total = 0;

        for (OrderItemRequest itemRequest : request.items()) {

            Product product = productRepository.findById(itemRequest.productId())
                    .orElseThrow(() -> new ProductNotFoundException(itemRequest.productId()));

            if (itemRequest.quantity() > product.getStock()) {
                throw new StockInsufficientException(
                        product.getName(), itemRequest.quantity(), product.getStock());
            }

            // Descuenta el stock; la transacción revierte todo si algo falla
            product.setStock(product.getStock() - itemRequest.quantity());

            OrderItem item = new OrderItem(product, itemRequest.quantity(), product.getPrice());
            order.addItem(item);
            total += item.getSubtotal();
        }

        order.setTotal(total);
        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public List<Order> listAll() {
        return orderRepository.findAllWithItems();
    }

    @Transactional(readOnly = true)
    public Order getOrderById(Long id) {
        return orderRepository.findByIdWithItems(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<Order> listByUserId(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("El id de usuario debe ser positivo");
        }
        return orderRepository.findByUserIdWithItems(userId);
    }

    @Transactional
    public Order updateStatus(Long id, OrderStatus status) {
        Order order = getOrderById(id);
        order.setStatus(status);
        return order;
    }

    // Validaciones que no dependen de la base de datos
    private void validateRequest(OrderRequest request) {

        if (request.userId() == null || request.userId() <= 0) {
            throw new IllegalArgumentException("El id de usuario es obligatorio y debe ser positivo");
        }

        if (request.items() == null || request.items().isEmpty()) {
            throw new IllegalArgumentException("El pedido debe tener al menos un producto");
        }

        Set<Long> productIds = new HashSet<>();
        for (OrderItemRequest item : request.items()) {

            if (item.productId() == null) {
                throw new IllegalArgumentException("El producto es obligatorio");
            }

            if (item.quantity() <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
            }

            if (!productIds.add(item.productId())) {
                throw new IllegalArgumentException("El pedido no puede tener productos duplicados");
            }
        }
    }
}
