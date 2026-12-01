package com.cursospringboot.init.application.service;

import java.util.ArrayList;
import java.util.List;

import com.cursospringboot.init.application.port.out.PedidoRepositoryPort;
import com.cursospringboot.init.domain.model.Pedido;

/**
 * Adaptador de salida en memoria, solo para tests. Demuestra que la aplicación
 * puede funcionar sin base de datos: basta con implementar el puerto.
 */
class InMemoryPedidoRepository implements PedidoRepositoryPort {

	private final List<Pedido> pedidos = new ArrayList<>();
	private int siguienteId = 1;

	@Override
	public Pedido guardar(Pedido pedido) {
		Pedido guardado = new Pedido(siguienteId++, pedido.codigoProducto(), pedido.unidades(),
				pedido.total(), pedido.fechaPedido());
		pedidos.add(guardado);
		return guardado;
	}

	@Override
	public List<Pedido> buscarTodos() {
		return List.copyOf(pedidos);
	}
}
