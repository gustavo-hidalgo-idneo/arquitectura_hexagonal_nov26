package com.cursospringboot.init.infrastructure.adapter.in.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cursospringboot.init.domain.model.Pedido;
import com.cursospringboot.init.domain.port.in.ConsultarPedidosUseCase;
import com.cursospringboot.init.domain.port.in.RegistrarPedidoCommand;
import com.cursospringboot.init.domain.port.in.RegistrarPedidoUseCase;
import com.cursospringboot.init.infrastructure.adapter.in.web.dto.CrearPedidoRequest;
import com.cursospringboot.init.infrastructure.adapter.in.web.dto.PedidoResponse;
import com.cursospringboot.init.infrastructure.adapter.in.web.mapper.PedidoWebMapper;

/**
 * Adaptador primario REST. Depende exclusivamente de los puertos de entrada (casos de uso)
 * y delega el tratamiento de errores de negocio en GlobalExceptionHandler.
 */
@CrossOrigin("*")
@RestController
@RequestMapping("/pedidos")
public class PedidoRestController {

    private final ConsultarPedidosUseCase consultarPedidosUseCase;
    private final RegistrarPedidoUseCase registrarPedidoUseCase;
    private final PedidoWebMapper pedidoWebMapper;

    public PedidoRestController(
            ConsultarPedidosUseCase consultarPedidosUseCase,
            RegistrarPedidoUseCase registrarPedidoUseCase,
            PedidoWebMapper pedidoWebMapper) {
        this.consultarPedidosUseCase = consultarPedidosUseCase;
        this.registrarPedidoUseCase = registrarPedidoUseCase;
        this.pedidoWebMapper = pedidoWebMapper;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<PedidoResponse>> obtenerPedidos() {
        List<PedidoResponse> respuesta = consultarPedidosUseCase.consultarTodos()
                .stream()
                .map(pedidoWebMapper::toResponse)
                .toList();
        return ResponseEntity.ok(respuesta);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PedidoResponse> altaPedido(@RequestBody CrearPedidoRequest request) {
        RegistrarPedidoCommand command = pedidoWebMapper.toCommand(request);
        Pedido pedidoCreado = registrarPedidoUseCase.registrarPedido(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoWebMapper.toResponse(pedidoCreado));
    }
}
