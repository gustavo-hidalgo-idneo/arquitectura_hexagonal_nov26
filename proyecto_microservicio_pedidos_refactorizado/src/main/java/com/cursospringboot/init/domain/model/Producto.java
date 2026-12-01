package com.cursospringboot.init.domain.model;

import java.math.BigDecimal;

import com.cursospringboot.init.domain.exception.StockInsuficienteException;

/**
 * Producto del catálogo.
 * <p>
 * Es inmutable: las operaciones que cambian su estado (como descontar stock)
 * devuelven una nueva instancia en lugar de modificar la actual. Las reglas de
 * negocio sobre el producto (precio, stock) viven aquí y no en un servicio.
 * <p>
 * El constructor no valida a propósito: así se pueden reconstruir productos ya
 * existentes en base de datos sin que un dato histórico rompa la lectura. Las
 * reglas se aplican cuando se ejecutan las operaciones.
 */
public record Producto(int codigoProducto, String nombre, BigDecimal precio, int stock) {

	/**
	 * Devuelve una copia del producto con el stock reducido.
	 *
	 * @throws StockInsuficienteException si no hay unidades suficientes
	 */
	public Producto descontarStock(int unidades) {
		validarUnidades(unidades);
		if (unidades > stock) {
			throw new StockInsuficienteException(codigoProducto, unidades, stock);
		}
		return new Producto(codigoProducto, nombre, precio, stock - unidades);
	}

	/**
	 * Importe de comprar {@code unidades} de este producto (precio x unidades).
	 */
	public BigDecimal calcularImporte(int unidades) {
		validarUnidades(unidades);
		return precio.multiply(BigDecimal.valueOf(unidades));
	}

	private static void validarUnidades(int unidades) {
		if (unidades <= 0) {
			throw new IllegalArgumentException("Las unidades deben ser mayores que cero");
		}
	}
}
