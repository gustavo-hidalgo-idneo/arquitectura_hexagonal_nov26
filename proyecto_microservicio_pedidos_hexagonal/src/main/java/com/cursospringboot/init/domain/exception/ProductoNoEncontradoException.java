package com.cursospringboot.init.domain.exception;

/**
 * Se lanza cuando se solicita un pedido para un código de producto inexistente.
 */
public class ProductoNoEncontradoException extends DominioException {

    private static final long serialVersionUID = 1L;

    public ProductoNoEncontradoException(int codigoProducto) {
        super("No existe ningún producto con código: " + codigoProducto);
    }
}
