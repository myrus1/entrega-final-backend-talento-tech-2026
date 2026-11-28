package com.techlab.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.techlab.backend.model.OrderItem;

/**
 * Repositorio de líneas de pedido.
 * Se usa para saber si un producto ya fue pedido antes de eliminarlo.
 */
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    boolean existsByProductId(Long productId);
}
