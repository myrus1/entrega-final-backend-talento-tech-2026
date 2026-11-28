package com.techlab.backend.dto;

import com.techlab.backend.model.Product;

/**
 * Datos que devuelve la API para representar un producto.
 */
public record ProductResponse(
        Long id,
        String name,
        double price,
        int stock,
        String category,
        String description,
        String imageUrl) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getStock(),
                product.getCategory(),
                product.getDescription(),
                product.getImageUrl());
    }
}
