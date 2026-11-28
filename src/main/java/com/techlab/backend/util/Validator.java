package com.techlab.backend.util;

public class Validator {

    public static void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
    }

    public static void validatePrice(double price) {
        if (price < 0) {
            throw new IllegalArgumentException("El valor debe ser positivo");
        }
    }

    public static void validateStock(double stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("El valor debe ser positivo");
        }
    }

    public static void validateCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("La categoría no puede estar vacía");
        }
    }
}
