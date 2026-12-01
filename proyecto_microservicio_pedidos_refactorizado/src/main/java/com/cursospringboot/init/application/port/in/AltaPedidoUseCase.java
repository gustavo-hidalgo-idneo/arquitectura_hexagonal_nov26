package com.cursospringboot.init.application.port.in;

import com.cursospringboot.init.domain.model.Pedido;

/**
 * Caso de uso: dar de alta un pedido.
 */
public interface AltaPedidoUseCase {

	/**
	 * Crea el pedido y descuenta el stock del producto de forma atómica.
	 *
	 * @return el pedido creado, ya con su identificador, total y fecha
	 * @throws com.cursospringboot.init.domain.exception.ProductoNoEncontradoException si el producto no existe
	 * @throws com.cursospringboot.init.domain.exception.StockInsuficienteException    si no hay stock suficiente
	 */
	Pedido altaPedido(AltaPedidoCommand command);
}
