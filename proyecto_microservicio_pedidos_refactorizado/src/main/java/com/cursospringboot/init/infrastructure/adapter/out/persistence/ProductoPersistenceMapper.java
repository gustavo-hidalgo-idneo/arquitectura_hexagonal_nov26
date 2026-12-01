package com.cursospringboot.init.infrastructure.adapter.out.persistence;

import com.cursospringboot.init.domain.model.Producto;

/**
 * Traduce entre el modelo de dominio y la entidad JPA.
 */
final class ProductoPersistenceMapper {

	private ProductoPersistenceMapper() {
	}

	static ProductoJpaEntity toEntity(Producto producto) {
		return new ProductoJpaEntity(producto.codigoProducto(), producto.nombre(), producto.precio(),
				producto.stock());
	}

	static Producto toDomain(ProductoJpaEntity entity) {
		return new Producto(entity.getCodigoProducto(), entity.getProducto(), entity.getPrecio(),
				entity.getStock());
	}
}
