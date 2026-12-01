package com.cursospringboot.init.domain.port.out;

import java.util.List;

import com.cursospringboot.init.domain.model.Pedido;

/**
 * Puerto secundario (de salida) para la persistencia de pedidos.
 * Definido por el dominio e implementado por la capa de infraestructura.
 */
public interface PedidoRepositoryPort {

    List<Pedido> obtenerTodos();

    Pedido guardar(Pedido pedido);
}
