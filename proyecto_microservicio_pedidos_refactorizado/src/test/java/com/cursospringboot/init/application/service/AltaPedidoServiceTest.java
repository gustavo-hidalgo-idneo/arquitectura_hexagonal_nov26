package com.cursospringboot.init.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.cursospringboot.init.application.port.in.AltaPedidoCommand;
import com.cursospringboot.init.domain.exception.ProductoNoEncontradoException;
import com.cursospringboot.init.domain.exception.StockInsuficienteException;
import com.cursospringboot.init.domain.model.Pedido;
import com.cursospringboot.init.domain.model.Producto;

/**
 * Prueba el caso de uso con adaptadores en memoria: sin Spring, sin JPA y sin
 * base de datos.
 */
class AltaPedidoServiceTest {

	private static final Clock RELOJ_FIJO = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneOffset.UTC);

	private InMemoryPedidoRepository pedidos;
	private InMemoryProductoRepository productos;
	private AltaPedidoService servicio;

	@BeforeEach
	void setUp() {
		pedidos = new InMemoryPedidoRepository();
		productos = new InMemoryProductoRepository();
		productos.guardar(new Producto(1, "Teclado", new BigDecimal("25.50"), 10));
		servicio = new AltaPedidoService(pedidos, productos, RELOJ_FIJO);
	}

	@Test
	@DisplayName("Crea el pedido con id, total y fecha calculados por el sistema")
	void creaElPedido() {
		Pedido creado = servicio.altaPedido(new AltaPedidoCommand(1, 3));

		assertNotNull(creado.idPedido());
		assertEquals(1, creado.codigoProducto());
		assertEquals(3, creado.unidades());
		assertEquals(new BigDecimal("76.50"), creado.total());
		assertEquals(LocalDateTime.of(2026, 12, 1, 10, 0), creado.fechaPedido());
		assertEquals(1, pedidos.buscarTodos().size());
	}

	@Test
	@DisplayName("Descuenta el stock del producto (el original nunca lo persistía)")
	void descuentaElStock() {
		servicio.altaPedido(new AltaPedidoCommand(1, 4));

		assertEquals(6, productos.buscarPorCodigo(1).orElseThrow().stock());
	}

	@Test
	@DisplayName("Producto inexistente: lanza excepción y no se guarda nada")
	void productoInexistente() {
		assertThrows(ProductoNoEncontradoException.class,
				() -> servicio.altaPedido(new AltaPedidoCommand(99, 1)));

		assertTrue(pedidos.buscarTodos().isEmpty());
	}

	@Test
	@DisplayName("Stock insuficiente: lanza excepción, no crea pedido y no toca el stock")
	void stockInsuficiente() {
		assertThrows(StockInsuficienteException.class,
				() -> servicio.altaPedido(new AltaPedidoCommand(1, 11)));

		assertTrue(pedidos.buscarTodos().isEmpty());
		assertEquals(10, productos.buscarPorCodigo(1).orElseThrow().stock());
	}

	@Test
	@DisplayName("El comando rechaza unidades no positivas")
	void comandoInvalido() {
		assertThrows(IllegalArgumentException.class, () -> new AltaPedidoCommand(1, 0));
	}
}
