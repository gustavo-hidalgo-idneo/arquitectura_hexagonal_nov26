package com.cursospringboot.init.infrastructure.adapter.in.web.dto;

import com.cursospringboot.init.application.port.in.AltaPedidoCommand;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Cuerpo del POST /pedidos. Solo admite lo que el cliente puede decidir: qué
 * producto y cuántas unidades. Si el cliente envía además id, total o fecha,
 * simplemente se ignoran.
 * <p>
 * Se usan {@code Integer} (y no {@code int}) para poder distinguir un campo
 * ausente (null, error 400) de un cero.
 */
public record AltaPedidoRequest(
		@NotNull(message = "codigoProducto es obligatorio") Integer codigoProducto,
		@NotNull(message = "unidades es obligatorio")
		@Positive(message = "unidades debe ser mayor que cero") Integer unidades) {

	public AltaPedidoCommand toCommand() {
		return new AltaPedidoCommand(codigoProducto, unidades);
	}
}
