package com.cursospringboot.init.domain.port.in;

import com.cursospringboot.init.domain.model.Pedido;

/**
 * Puerto primario (de entrada) para dar de alta un nuevo pedido.
 */
public interface RegistrarPedidoUseCase {

    Pedido registrarPedido(RegistrarPedidoCommand command);
}
