package com.cursospringboot.init.domain.exception;

/**
 * Se lanza cuando el stock disponible de un producto no cubre las unidades solicitadas.
 */
public class StockInsuficienteException extends DominioException {

    private static final long serialVersionUID = 1L;

    public StockInsuficienteException(int codigoProducto, int stockDisponible, int unidadesSolicitadas) {
        super(String.format(
                "Stock insuficiente para el producto %d: disponible=%d, solicitado=%d",
                codigoProducto, stockDisponible, unidadesSolicitadas));
    }
}
