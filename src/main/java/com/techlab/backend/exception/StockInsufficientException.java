package com.techlab.backend.exception;

/**
 * Se lanza cuando la cantidad pedida supera el stock disponible de un producto.
 */
public class StockInsufficientException extends RuntimeException {

    public StockInsufficientException(String productName, int requested, int available) {
        super("Stock insuficiente para el producto '" + productName +
                "': solicitado " + requested + ", disponible " + available);
    }
}
