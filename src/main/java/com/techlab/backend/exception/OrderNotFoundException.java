package com.techlab.backend.exception;

/**
 * Se lanza cuando se busca un pedido que no existe.
 */
public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(Long id) {
        super("Pedido no encontrado con id: " + id);
    }
}
