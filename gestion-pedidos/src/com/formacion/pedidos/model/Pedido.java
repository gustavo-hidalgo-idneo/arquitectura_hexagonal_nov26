package com.formacion.pedidos.model;

import java.util.Map;

public class Pedido {
	private Long id;
	private Producto productos;
	private Map<Long, LineaPedido> lineasPorProducto;
    private EstadoPedido estado;

	

}
