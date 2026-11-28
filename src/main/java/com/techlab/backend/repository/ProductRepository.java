package com.techlab.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.techlab.backend.model.Product;

/**
 * Repositorio de productos.
 * Reemplaza la colección en memoria que usaba el proyecto original.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {
}
