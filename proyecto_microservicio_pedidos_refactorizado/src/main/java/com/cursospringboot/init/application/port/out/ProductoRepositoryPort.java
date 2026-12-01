package com.cursospringboot.init.application.port.out;

import java.util.Optional;

import com.cursospringboot.init.domain.model.Producto;

/**
 * Puerto de salida: persistencia de productos.
 */
public interface ProductoRepositoryPort {

	Optional<Producto> buscarPorCodigo(int codigoProducto);

	Producto guardar(Producto producto);
}
