package com.cursospringboot.init.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.cursospringboot.init.domain.exception.StockInsuficienteException;

class ProductoTest {

	private final Producto producto = new Producto(1, "Teclado", new BigDecimal("25.50"), 10);

	@Test
	@DisplayName("Descontar stock devuelve un producto nuevo y no modifica el original")
	void descontarStock() {
		Producto actualizado = producto.descontarStock(4);

		assertEquals(6, actualizado.stock());
		assertEquals(10, producto.stock());
	}

	@Test
	@DisplayName("Se puede descontar todo el stock disponible")
	void descontarTodoElStock() {
		assertEquals(0, producto.descontarStock(10).stock());
	}

	@Test
	@DisplayName("Pedir más unidades que el stock lanza StockInsuficienteException")
	void stockInsuficiente() {
		StockInsuficienteException ex = assertThrows(StockInsuficienteException.class,
				() -> producto.descontarStock(11));

		assertEquals(1, ex.getCodigoProducto());
		assertEquals(11, ex.getUnidadesSolicitadas());
		assertEquals(10, ex.getStockDisponible());
	}

	@Test
	@DisplayName("Las unidades deben ser positivas")
	void unidadesNoPositivas() {
		assertThrows(IllegalArgumentException.class, () -> producto.descontarStock(0));
		assertThrows(IllegalArgumentException.class, () -> producto.descontarStock(-1));
		assertThrows(IllegalArgumentException.class, () -> producto.calcularImporte(0));
	}

	@Test
	@DisplayName("El importe es precio x unidades")
	void calcularImporte() {
		assertEquals(new BigDecimal("76.50"), producto.calcularImporte(3));
	}
}
