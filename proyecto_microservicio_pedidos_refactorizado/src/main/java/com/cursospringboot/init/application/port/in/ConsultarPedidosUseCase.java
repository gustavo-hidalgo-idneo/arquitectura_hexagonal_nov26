package com.cursospringboot.init.application.port.in;

import java.util.List;

import com.cursospringboot.init.domain.model.Pedido;

/**
 * Caso de uso: consultar todos los pedidos.
 */
public interface ConsultarPedidosUseCase {

	List<Pedido> consultarPedidos();
}
