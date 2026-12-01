package com.cursospringboot.init.infrastructure.adapter.out.persistence;

import com.cursospringboot.init.domain.model.Pedido;

/**
 * Traduce entre el modelo de dominio y la entidad JPA.
 */
final class PedidoPersistenceMapper {

	private PedidoPersistenceMapper() {
	}

	static PedidoJpaEntity toEntity(Pedido pedido) {
		return new PedidoJpaEntity(pedido.idPedido(), pedido.codigoProducto(), pedido.unidades(),
				pedido.total(), pedido.fechaPedido());
	}

	static Pedido toDomain(PedidoJpaEntity entity) {
		return new Pedido(entity.getIdPedido(), entity.getCodigoProducto(), entity.getUnidades(),
				entity.getTotal(), entity.getFechaPedido());
	}
}
