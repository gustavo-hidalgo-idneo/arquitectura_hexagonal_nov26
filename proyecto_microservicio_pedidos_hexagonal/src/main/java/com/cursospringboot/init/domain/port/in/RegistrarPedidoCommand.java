package com.cursospringboot.init.domain.port.in;

import com.cursospringboot.init.domain.exception.DatosPedidoInvalidosException;

/**
 * Objeto inmutable de comando que encapsula y autovalida los datos requeridos
 * para ejecutar el caso de uso de alta de pedido.
 */
public record RegistrarPedidoCommand(int codigoProducto, int unidades) {

    public RegistrarPedidoCommand {
        if (codigoProducto <= 0) {
            throw new DatosPedidoInvalidosException("El código de producto debe ser mayor que cero.");
        }
        if (unidades <= 0) {
            throw new DatosPedidoInvalidosException("El número de unidades debe ser mayor que cero.");
        }
    }
}
