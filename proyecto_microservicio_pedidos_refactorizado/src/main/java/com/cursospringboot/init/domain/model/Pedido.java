package com.cursospringboot.init.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Pedido de un producto.
 * <p>
 * El identificador es {@code null} hasta que el pedido se persiste. El total y
 * la fecha nunca los decide quien llama: se calculan al crear el pedido con
 * {@link #nuevo(Producto, int, LocalDateTime)}.
 */
public record Pedido(Integer idPedido, int codigoProducto, int unidades, BigDecimal total,
		LocalDateTime fechaPedido) {

	/**
	 * Crea un pedido nuevo (todavía sin identificador) calculando su total a
	 * partir del precio actual del producto.
	 */
	public static Pedido nuevo(Producto producto, int unidades, LocalDateTime fechaPedido) {
		Objects.requireNonNull(producto, "El producto es obligatorio");
		Objects.requireNonNull(fechaPedido, "La fecha del pedido es obligatoria");
		return new Pedido(null, producto.codigoProducto(), unidades,
				producto.calcularImporte(unidades), fechaPedido);
	}
}
