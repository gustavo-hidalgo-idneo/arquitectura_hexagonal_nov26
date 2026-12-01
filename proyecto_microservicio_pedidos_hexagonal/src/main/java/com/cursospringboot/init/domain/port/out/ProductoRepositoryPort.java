package com.cursospringboot.init.domain.port.out;

import java.util.Optional;

import com.cursospringboot.init.domain.model.Producto;

/**
 * Puerto secundario (de salida) para consultar y actualizar productos.
 */
public interface ProductoRepositoryPort {

    Optional<Producto> buscarPorCodigo(int codigoProducto);

    Producto guardar(Producto producto);
}
