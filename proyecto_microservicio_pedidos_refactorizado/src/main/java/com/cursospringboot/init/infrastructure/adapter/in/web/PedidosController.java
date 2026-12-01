package com.cursospringboot.init.infrastructure.adapter.in.web;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cursospringboot.init.application.port.in.AltaPedidoUseCase;
import com.cursospringboot.init.application.port.in.ConsultarPedidosUseCase;
import com.cursospringboot.init.infrastructure.adapter.in.web.dto.AltaPedidoRequest;
import com.cursospringboot.init.infrastructure.adapter.in.web.dto.PedidoResponse;

import jakarta.validation.Valid;

/**
 * Adaptador de entrada REST. Traduce HTTP a llamadas a casos de uso y el
 * resultado a HTTP. No contiene lógica de negocio y solo conoce los puertos de
 * entrada (interfaces), nunca las implementaciones ni la persistencia.
 */
@CrossOrigin("*")
@RestController
@RequestMapping("/pedidos")
public class PedidosController {

	private final ConsultarPedidosUseCase consultarPedidos;
	private final AltaPedidoUseCase altaPedido;

	public PedidosController(ConsultarPedidosUseCase consultarPedidos, AltaPedidoUseCase altaPedido) {
		this.consultarPedidos = consultarPedidos;
		this.altaPedido = altaPedido;
	}

	@GetMapping
	public ResponseEntity<List<PedidoResponse>> pedidos() {
		List<PedidoResponse> respuesta = consultarPedidos.consultarPedidos().stream()
				.map(PedidoResponse::desde)
				.toList();
		return ResponseEntity.ok(respuesta);
	}

	@PostMapping
	public ResponseEntity<Void> altaPedido(@Valid @RequestBody AltaPedidoRequest request) {
		altaPedido.altaPedido(request.toCommand());
		return ResponseEntity.ok().build();
	}
}
