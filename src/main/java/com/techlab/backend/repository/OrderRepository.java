package com.techlab.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.techlab.backend.model.Order;

/**
 * Repositorio de pedidos.
 * Las consultas cargan los items y sus productos para evitar el problema N+1.
 */
public interface OrderRepository extends JpaRepository<Order, Long> {

    @EntityGraph(attributePaths = {"items", "items.product"})
    @Query("select distinct o from Order o order by o.createdAt desc")
    List<Order> findAllWithItems();

    @EntityGraph(attributePaths = {"items", "items.product"})
    @Query("select o from Order o where o.id = :id")
    Optional<Order> findByIdWithItems(@Param("id") Long id);

    @EntityGraph(attributePaths = {"items", "items.product"})
    @Query("select distinct o from Order o where o.userId = :userId order by o.createdAt desc")
    List<Order> findByUserIdWithItems(@Param("userId") Long userId);
}
