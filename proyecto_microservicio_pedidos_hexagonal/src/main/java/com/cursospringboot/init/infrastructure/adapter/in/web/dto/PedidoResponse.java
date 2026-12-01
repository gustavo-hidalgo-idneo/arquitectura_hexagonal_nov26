package com.cursospringboot.init.infrastructure.adapter.in.web.dto;

import java.time.LocalDateTime;

/**
 * DTO de salida que mantiene el contrato JSON esperado por los clientes del microservicio.
 */
public record PedidoResponse(
        Integer idPedido,
        Integer codigoProducto,
        Integer unidades,
        Double total,
        LocalDateTime fechaPedido) {
}
