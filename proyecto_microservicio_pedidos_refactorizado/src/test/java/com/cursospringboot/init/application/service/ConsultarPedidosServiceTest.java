package com.cursospringboot.init.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.cursospringboot.init.domain.model.Pedido;

class ConsultarPedidosServiceTest {

	private final InMemoryPedidoRepository pedidos = new InMemoryPedidoRepository();
	private final ConsultarPedidosService servicio = new ConsultarPedidosService(pedidos);

	@Test
	@DisplayName("Sin pedidos devuelve una lista vacía")
	void sinPedidos() {
		assertTrue(servicio.consultarPedidos().isEmpty());
	}

	@Test
	@DisplayName("Devuelve todos los pedidos guardados")
	void conPedidos() {
		LocalDateTime fecha = LocalDateTime.of(2026, 12, 1, 10, 0);
		pedidos.guardar(new Pedido(null, 1, 2, new BigDecimal("10.00"), fecha));
		pedidos.guardar(new Pedido(null, 2, 1, new BigDecimal("5.00"), fecha));

		List<Pedido> resultado = servicio.consultarPedidos();

		assertEquals(2, resultado.size());
	}
}
