package com.cursospringboot.init.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

import com.cursospringboot.init.domain.exception.DatosPedidoInvalidosException;
import com.cursospringboot.init.domain.exception.StockInsuficienteException;

/**
 * Entidad rica de dominio que representa un Producto y protege sus invariantes de stock y precio.
 * Libre de anotaciones JPA o de transporte HTTP.
 */
public class Producto {

    private final int codigoProducto;
    private final String nombre;
    private final BigDecimal precioUnitario;
    private int stock;

    public Producto(int codigoProducto, String nombre, BigDecimal precioUnitario, int stock) {
        if (codigoProducto <= 0) {
            throw new DatosPedidoInvalidosException("El código de producto debe ser positivo.");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new DatosPedidoInvalidosException("El nombre del producto no puede estar vacío.");
        }
        if (precioUnitario == null || precioUnitario.compareTo(BigDecimal.ZERO) < 0) {
            throw new DatosPedidoInvalidosException("El precio del producto no puede ser nulo ni negativo.");
        }
        if (stock < 0) {
            throw new DatosPedidoInvalidosException("El stock del producto no puede ser negativo.");
        }
        this.codigoProducto = codigoProducto;
        this.nombre = nombre.trim();
        this.precioUnitario = precioUnitario.setScale(2, RoundingMode.HALF_UP);
        this.stock = stock;
    }

    /**
     * Regla de negocio encapsulada: valida disponibilidad y descuenta las unidades del inventario.
     */
    public void descontarStock(int unidades) {
        if (unidades <= 0) {
            throw new DatosPedidoInvalidosException("Las unidades a descontar deben ser mayores que cero.");
        }
        if (this.stock < unidades) {
            throw new StockInsuficienteException(this.codigoProducto, this.stock, unidades);
        }
        this.stock -= unidades;
    }

    public BigDecimal calcularImportePara(int unidades) {
        if (unidades <= 0) {
            throw new DatosPedidoInvalidosException("Las unidades deben ser mayores que cero para calcular el importe.");
        }
        return this.precioUnitario
                .multiply(BigDecimal.valueOf(unidades))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public int getCodigoProducto() {
        return codigoProducto;
    }

    public String getNombre() {
        return nombre;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public int getStock() {
        return stock;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Producto that)) return false;
        return codigoProducto == that.codigoProducto;
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigoProducto);
    }
}
