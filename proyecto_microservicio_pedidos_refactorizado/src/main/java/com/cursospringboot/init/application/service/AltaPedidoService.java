package com.cursospringboot.init.application.service;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cursospringboot.init.application.port.in.AltaPedidoCommand;
import com.cursospringboot.init.application.port.in.AltaPedidoUseCase;
import com.cursospringboot.init.application.port.out.PedidoRepositoryPort;
import com.cursospringboot.init.application.port.out.ProductoRepositoryPort;
import com.cursospringboot.init.domain.exception.ProductoNoEncontradoException;
import com.cursospringboot.init.domain.model.Pedido;
import com.cursospringboot.init.domain.model.Producto;

/**
 * Orquesta el alta de un pedido. No contiene reglas de negocio: se limita a
 * coordinar el dominio ({@link Producto}, {@link Pedido}) con los puertos de
 * salida.
 * <p>
 * Es transaccional: el pedido y el descuento de stock se confirman juntos o no
 * se confirma ninguno de los dos.
 */
@Service
@Transactional
public class AltaPedidoService implements AltaPedidoUseCase {

	private final PedidoRepositoryPort pedidoRepository;
	private final ProductoRepositoryPort productoRepository;
	private final Clock clock;

	public AltaPedidoService(PedidoRepositoryPort pedidoRepository,
			ProductoRepositoryPort productoRepository, Clock clock) {
		this.pedidoRepository = pedidoRepository;
		this.productoRepository = productoRepository;
		this.clock = clock;
	}

	@Override
	public Pedido altaPedido(AltaPedidoCommand command) {
		Producto producto = productoRepository.buscarPorCodigo(command.codigoProducto())
				.orElseThrow(() -> new ProductoNoEncontradoException(command.codigoProducto()));

		// Ambas operaciones aplican reglas del dominio y pueden lanzar excepción
		// (stock insuficiente) antes de que se persista nada.
		Producto productoActualizado = producto.descontarStock(command.unidades());
		Pedido pedido = Pedido.nuevo(producto, command.unidades(), LocalDateTime.now(clock));

		productoRepository.guardar(productoActualizado);
		return pedidoRepository.guardar(pedido);
	}
}
