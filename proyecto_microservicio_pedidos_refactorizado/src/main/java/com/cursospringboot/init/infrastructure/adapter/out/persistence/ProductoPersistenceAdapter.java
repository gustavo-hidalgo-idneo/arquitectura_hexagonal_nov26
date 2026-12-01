package com.cursospringboot.init.infrastructure.adapter.out.persistence;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.cursospringboot.init.application.port.out.ProductoRepositoryPort;
import com.cursospringboot.init.domain.model.Producto;

/**
 * Adaptador de salida: implementa el puerto de productos usando Spring Data JPA.
 */
@Component
class ProductoPersistenceAdapter implements ProductoRepositoryPort {

	private final ProductoJpaRepository repository;

	ProductoPersistenceAdapter(ProductoJpaRepository repository) {
		this.repository = repository;
	}

	@Override
	public Optional<Producto> buscarPorCodigo(int codigoProducto) {
		return repository.findById(codigoProducto).map(ProductoPersistenceMapper::toDomain);
	}

	@Override
	public Producto guardar(Producto producto) {
		ProductoJpaEntity guardado = repository.save(ProductoPersistenceMapper.toEntity(producto));
		return ProductoPersistenceMapper.toDomain(guardado);
	}
}
