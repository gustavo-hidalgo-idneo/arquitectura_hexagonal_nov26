package com.cursospringboot.init.infrastructure.adapter.in.web.dto;

/**
 * DTO de entrada para la creación de un pedido vía API REST.
 * Expone únicamente los datos que el cliente externo tiene permitido enviar,
 * evitando vulnerabilidades de Mass Assignment sobre idPedido, total o fechaPedido.
 */
public record CrearPedidoRequest(Integer codigoProducto, Integer unidades) {
}
