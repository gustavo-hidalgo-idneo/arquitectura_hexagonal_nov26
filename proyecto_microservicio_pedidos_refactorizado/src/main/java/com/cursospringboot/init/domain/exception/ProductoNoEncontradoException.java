package com.cursospringboot.init.domain.exception;

/**
 * Se lanza cuando se opera sobre un producto que no existe en el catálogo.
 */
public class ProductoNoEncontradoException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	private final int codigoProducto;

	public ProductoNoEncontradoException(int codigoProducto) {
		super("No existe el producto con código " + codigoProducto);
		this.codigoProducto = codigoProducto;
	}

	public int getCodigoProducto() {
		return codigoProducto;
	}
}
