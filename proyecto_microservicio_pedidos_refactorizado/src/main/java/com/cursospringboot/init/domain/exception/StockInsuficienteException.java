package com.cursospringboot.init.domain.exception;

/**
 * Se lanza cuando se piden más unidades de las que hay en stock.
 */
public class StockInsuficienteException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	private final int codigoProducto;
	private final int unidadesSolicitadas;
	private final int stockDisponible;

	public StockInsuficienteException(int codigoProducto, int unidadesSolicitadas, int stockDisponible) {
		super("Stock insuficiente para el producto " + codigoProducto
				+ ": solicitadas " + unidadesSolicitadas + ", disponibles " + stockDisponible);
		this.codigoProducto = codigoProducto;
		this.unidadesSolicitadas = unidadesSolicitadas;
		this.stockDisponible = stockDisponible;
	}

	public int getCodigoProducto() {
		return codigoProducto;
	}

	public int getUnidadesSolicitadas() {
		return unidadesSolicitadas;
	}

	public int getStockDisponible() {
		return stockDisponible;
	}
}
