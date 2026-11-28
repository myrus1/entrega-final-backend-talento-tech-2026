package com.techlab.backend.exception;

/**
 * Se lanza cuando se busca, actualiza o elimina un producto que no existe.
 */
public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(Long id) {
        super("Producto no encontrado con id: " + id);
    }
}
