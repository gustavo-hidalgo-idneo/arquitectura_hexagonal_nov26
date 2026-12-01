package com.cursospringboot.init.domain.port.in;

import java.util.List;

import com.cursospringboot.init.domain.model.Pedido;

/**
 * Puerto primario (de entrada) para consultar el listado de pedidos registrados.
 */
public interface ConsultarPedidosUseCase {

    List<Pedido> consultarTodos();
}
