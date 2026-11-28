package com.techlab.backend.exception;

/**
 * Se lanza cuando se intenta eliminar un producto que forma parte de un pedido.
 */
public class ProductInUseException extends RuntimeException {

    public ProductInUseException(Long id) {
        super("No se puede eliminar el producto con id: " + id + " porque tiene pedidos asociados");
    }
}
