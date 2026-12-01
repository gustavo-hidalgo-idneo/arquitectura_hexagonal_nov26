package com.cursospringboot.init.application.port.out;

import java.util.List;

import com.cursospringboot.init.domain.model.Pedido;

/**
 * Puerto de salida: persistencia de pedidos.
 * <p>
 * Lo define la aplicación con su propio lenguaje; cómo se implementa (JPA,
 * JDBC, memoria...) es asunto de un adaptador.
 */
public interface PedidoRepositoryPort {

	/**
	 * Guarda el pedido y lo devuelve con el identificador asignado.
	 */
	Pedido guardar(Pedido pedido);

	List<Pedido> buscarTodos();
}
