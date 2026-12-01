package com.cursospringboot.init.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PedidoTest {

	private static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 1, 10, 0);

	private final Producto producto = new Producto(7, "Ratón", new BigDecimal("12.00"), 5);

	@Test
	@DisplayName("Un pedido nuevo no tiene id y calcula el total a partir del producto")
	void pedidoNuevo() {
		Pedido pedido = Pedido.nuevo(producto, 3, AHORA);

		assertNull(pedido.idPedido());
		assertEquals(7, pedido.codigoProducto());
		assertEquals(3, pedido.unidades());
		assertEquals(new BigDecimal("36.00"), pedido.total());
		assertEquals(AHORA, pedido.fechaPedido());
	}

	@Test
	@DisplayName("No se puede crear un pedido con unidades no positivas")
	void unidadesInvalidas() {
		assertThrows(IllegalArgumentException.class, () -> Pedido.nuevo(producto, 0, AHORA));
	}
}
