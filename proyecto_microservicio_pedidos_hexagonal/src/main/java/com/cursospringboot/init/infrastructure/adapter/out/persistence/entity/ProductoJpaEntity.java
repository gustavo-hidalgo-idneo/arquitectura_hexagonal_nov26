package com.cursospringboot.init.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entidad de infraestructura JPA acoplada exclusivamente a la tabla 'productos'.
 * Corrige el defecto del proyecto original añadiendo el constructor vacío exigido por JPA/Hibernate.
 */
@Entity
@Table(name = "productos")
public class ProductoJpaEntity {

    @Id
    @Column(name = "codigoProducto")
    private Integer codigoProducto;

    @Column(name = "producto", nullable = false)
    private String producto;

    @Column(name = "precio", nullable = false)
    private Double precio;

    @Column(name = "stock", nullable = false)
    private Integer stock;

    protected ProductoJpaEntity() {
        // Constructor sin argumentos requerido por JPA/Hibernate
    }

    public ProductoJpaEntity(Integer codigoProducto, String producto, Double precio, Integer stock) {
        this.codigoProducto = codigoProducto;
        this.producto = producto;
        this.precio = precio;
        this.stock = stock;
    }

    public Integer getCodigoProducto() {
        return codigoProducto;
    }

    public void setCodigoProducto(Integer codigoProducto) {
        this.codigoProducto = codigoProducto;
    }

    public String getProducto() {
        return producto;
    }

    public void setProducto(String producto) {
        this.producto = producto;
    }

    public Double getPrecio() {
        return precio;
    }

    public void setPrecio(Double precio) {
        this.precio = precio;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }
}
