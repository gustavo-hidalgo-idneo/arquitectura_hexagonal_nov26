package com.cursospringboot.init.infrastructure.adapter.in.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.cursospringboot.init.domain.model.Pedido;

/**
 * Representación REST de un pedido. Los nombres de los campos son los mismos
 * que expone el API original, de modo que los clientes no notan el cambio.
 */
public record PedidoResponse(Integer idPedido, int codigoProducto, int unidades, BigDecimal total,
		LocalDateTime fechaPedido) {

	public static PedidoResponse desde(Pedido pedido) {
		return new PedidoResponse(pedido.idPedido(), pedido.codigoProducto(), pedido.unidades(),
				pedido.total(), pedido.fechaPedido());
	}
}
