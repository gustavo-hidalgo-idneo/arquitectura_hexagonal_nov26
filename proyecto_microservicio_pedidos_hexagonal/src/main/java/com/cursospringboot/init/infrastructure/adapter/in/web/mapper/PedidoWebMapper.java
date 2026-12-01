package com.cursospringboot.init.infrastructure.adapter.in.web.mapper;

import org.springframework.stereotype.Component;

import com.cursospringboot.init.domain.exception.DatosPedidoInvalidosException;
import com.cursospringboot.init.domain.model.Pedido;
import com.cursospringboot.init.domain.port.in.RegistrarPedidoCommand;
import com.cursospringboot.init.infrastructure.adapter.in.web.dto.CrearPedidoRequest;
import com.cursospringboot.init.infrastructure.adapter.in.web.dto.PedidoResponse;

/**
 * Traduce objetos entre la capa de transporte HTTP (DTOs) y el núcleo de dominio.
 */
@Component
public class PedidoWebMapper {

    public RegistrarPedidoCommand toCommand(CrearPedidoRequest request) {
        if (request == null) {
            throw new DatosPedidoInvalidosException("El cuerpo de la petición no puede ser nulo.");
        }
        if (request.codigoProducto() == null) {
            throw new DatosPedidoInvalidosException("El campo 'codigoProducto' es obligatorio.");
        }
        if (request.unidades() == null) {
            throw new DatosPedidoInvalidosException("El campo 'unidades' es obligatorio.");
        }
        return new RegistrarPedidoCommand(request.codigoProducto(), request.unidades());
    }

    public PedidoResponse toResponse(Pedido pedido) {
        return new PedidoResponse(
                pedido.getIdPedido(),
                pedido.getCodigoProducto(),
                pedido.getUnidades(),
                pedido.getTotal().doubleValue(),
                pedido.getFechaPedido());
    }
}
