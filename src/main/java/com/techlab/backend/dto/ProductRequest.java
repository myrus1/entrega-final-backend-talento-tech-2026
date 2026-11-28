package com.techlab.backend.dto;

import com.techlab.backend.model.Product;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Datos que recibe la API para crear o actualizar un producto.
 * No incluye el id porque lo administra la base de datos.
 */
public record ProductRequest(
        @NotBlank(message = "El nombre no puede estar vacío")
        String name,

        @PositiveOrZero(message = "El valor debe ser positivo")
        double price,

        @PositiveOrZero(message = "El valor debe ser positivo")
        int stock,

        @NotBlank(message = "La categoría no puede estar vacía")
        String category,

        String description,

        String imageUrl) {

    public Product toEntity() {
        return new Product(name, price, stock, category, description, imageUrl);
    }
}
