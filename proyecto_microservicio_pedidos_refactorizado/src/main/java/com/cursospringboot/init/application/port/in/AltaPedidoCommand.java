package com.cursospringboot.init.application.port.in;

/**
 * Datos necesarios para dar de alta un pedido.
 * <p>
 * Solo contiene lo que realmente decide quien hace el pedido: qué producto y
 * cuántas unidades. El identificador, el total y la fecha los calcula el
 * sistema, por eso no forman parte del comando.
 */
public record AltaPedidoCommand(int codigoProducto, int unidades) {

	public AltaPedidoCommand {
		if (unidades <= 0) {
			throw new IllegalArgumentException("Las unidades deben ser mayores que cero");
		}
	}
}
