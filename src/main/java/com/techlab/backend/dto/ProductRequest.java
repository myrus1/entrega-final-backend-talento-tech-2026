package com.techlab.backend.dto;

import com.techlab.backend.model.Product;

/**
 * Datos que recibe la API para crear o actualizar un producto.
 * No incluye el id porque lo administra la base de datos.
 */
public record ProductRequest(
        String name,
        double price,
        int stock,
        String category) {

    public Product toEntity() {
        return new Product(name, price, stock, category);
    }
}
