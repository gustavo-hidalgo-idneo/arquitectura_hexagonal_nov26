package com.cursospringboot.init.application.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import com.cursospringboot.init.application.port.out.ProductoRepositoryPort;
import com.cursospringboot.init.domain.model.Producto;

/**
 * Adaptador de salida en memoria, solo para tests.
 */
class InMemoryProductoRepository implements ProductoRepositoryPort {

	private final Map<Integer, Producto> productos = new HashMap<>();

	@Override
	public Optional<Producto> buscarPorCodigo(int codigoProducto) {
		return Optional.ofNullable(productos.get(codigoProducto));
	}

	@Override
	public Producto guardar(Producto producto) {
		productos.put(producto.codigoProducto(), producto);
		return producto;
	}
}
