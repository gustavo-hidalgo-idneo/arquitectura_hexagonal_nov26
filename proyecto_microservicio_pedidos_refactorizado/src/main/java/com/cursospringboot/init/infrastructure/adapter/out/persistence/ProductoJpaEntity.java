package com.cursospringboot.init.infrastructure.adapter.out.persistence;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Representación de un producto en la tabla {@code productos}.
 * <p>
 * Nota: el campo {@code producto} es el nombre del producto; se conserva con
 * ese nombre porque es el de la columna existente. En el dominio se llama
 * {@code nombre}.
 */
@Entity
@Table(name = "productos")
public class ProductoJpaEntity {

	@Id
	private Integer codigoProducto;
	private String producto;
	private BigDecimal precio;
	private int stock;

	/** Requerido por JPA (la entidad original no lo tenía). */
	protected ProductoJpaEntity() {
	}

	ProductoJpaEntity(Integer codigoProducto, String producto, BigDecimal precio, int stock) {
		this.codigoProducto = codigoProducto;
		this.producto = producto;
		this.precio = precio;
		this.stock = stock;
	}

	Integer getCodigoProducto() {
		return codigoProducto;
	}

	String getProducto() {
		return producto;
	}

	BigDecimal getPrecio() {
		return precio;
	}

	int getStock() {
		return stock;
	}
}
