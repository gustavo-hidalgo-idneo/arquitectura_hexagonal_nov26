package com.cursospringboot.init.application.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cursospringboot.init.application.port.in.ConsultarPedidosUseCase;
import com.cursospringboot.init.application.port.out.PedidoRepositoryPort;
import com.cursospringboot.init.domain.model.Pedido;

@Service
@Transactional(readOnly = true)
public class ConsultarPedidosService implements ConsultarPedidosUseCase {

	private final PedidoRepositoryPort pedidoRepository;

	public ConsultarPedidosService(PedidoRepositoryPort pedidoRepository) {
		this.pedidoRepository = pedidoRepository;
	}

	@Override
	public List<Pedido> consultarPedidos() {
		return pedidoRepository.buscarTodos();
	}
}
