package com.cursospringboot.init.infrastructure.adapter.out.persistence;

import java.util.List;

import org.springframework.stereotype.Component;

import com.cursospringboot.init.application.port.out.PedidoRepositoryPort;
import com.cursospringboot.init.domain.model.Pedido;

/**
 * Adaptador de salida: implementa el puerto de pedidos usando Spring Data JPA.
 */
@Component
class PedidoPersistenceAdapter implements PedidoRepositoryPort {

	private final PedidoJpaRepository repository;

	PedidoPersistenceAdapter(PedidoJpaRepository repository) {
		this.repository = repository;
	}

	@Override
	public Pedido guardar(Pedido pedido) {
		PedidoJpaEntity guardado = repository.save(PedidoPersistenceMapper.toEntity(pedido));
		return PedidoPersistenceMapper.toDomain(guardado);
	}

	@Override
	public List<Pedido> buscarTodos() {
		return repository.findAll().stream()
				.map(PedidoPersistenceMapper::toDomain)
				.toList();
	}
}
