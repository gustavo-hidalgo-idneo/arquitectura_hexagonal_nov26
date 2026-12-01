package com.cursospringboot.init.application.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import com.cursospringboot.init.domain.exception.ProductoNoEncontradoException;
import com.cursospringboot.init.domain.model.Pedido;
import com.cursospringboot.init.domain.model.Producto;
import com.cursospringboot.init.domain.port.in.ConsultarPedidosUseCase;
import com.cursospringboot.init.domain.port.in.RegistrarPedidoCommand;
import com.cursospringboot.init.domain.port.in.RegistrarPedidoUseCase;
import com.cursospringboot.init.domain.port.out.PedidoRepositoryPort;
import com.cursospringboot.init.domain.port.out.ProductoRepositoryPort;

/**
 * Servicio de aplicación que implementa los puertos de entrada orquestando el dominio
 * y los puertos de salida. No tiene ninguna dependencia con Spring ni con JPA.
 */
public class GestionPedidosService implements ConsultarPedidosUseCase, RegistrarPedidoUseCase {

    private final PedidoRepositoryPort pedidoRepositoryPort;
    private final ProductoRepositoryPort productoRepositoryPort;
    private final Clock clock;

    public GestionPedidosService(
            PedidoRepositoryPort pedidoRepositoryPort,
            ProductoRepositoryPort productoRepositoryPort,
            Clock clock) {
        this.pedidoRepositoryPort = Objects.requireNonNull(pedidoRepositoryPort, "pedidoRepositoryPort es obligatorio");
        this.productoRepositoryPort = Objects.requireNonNull(productoRepositoryPort, "productoRepositoryPort es obligatorio");
        this.clock = Objects.requireNonNull(clock, "clock es obligatorio");
    }

    @Override
    public List<Pedido> consultarTodos() {
        return pedidoRepositoryPort.obtenerTodos();
    }

    @Override
    public Pedido registrarPedido(RegistrarPedidoCommand command) {
        Objects.requireNonNull(command, "El comando de alta de pedido no puede ser nulo.");

        Producto producto = productoRepositoryPort.buscarPorCodigo(command.codigoProducto())
                .orElseThrow(() -> new ProductoNoEncontradoException(command.codigoProducto()));

        Pedido nuevoPedido = Pedido.crearNuevo(producto, command.unidades(), LocalDateTime.now(clock));

        productoRepositoryPort.guardar(producto);
        return pedidoRepositoryPort.guardar(nuevoPedido);
    }
}
