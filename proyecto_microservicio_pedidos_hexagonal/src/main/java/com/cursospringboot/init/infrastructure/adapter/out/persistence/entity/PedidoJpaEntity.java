package com.cursospringboot.init.infrastructure.adapter.out.persistence.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entidad de infraestructura JPA acoplada exclusivamente a la tabla 'pedidos'.
 */
@Entity
@Table(name = "pedidos")
public class PedidoJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idPedido")
    private Integer idPedido;

    @Column(name = "codigoProducto", nullable = false)
    private Integer codigoProducto;

    @Column(name = "unidades", nullable = false)
    private Integer unidades;

    @Column(name = "total", nullable = false)
    private Double total;

    @Column(name = "fechaPedido", nullable = false)
    private LocalDateTime fechaPedido;

    protected PedidoJpaEntity() {
        // Constructor sin argumentos requerido por la especificación JPA
    }

    public PedidoJpaEntity(
            Integer idPedido,
            Integer codigoProducto,
            Integer unidades,
            Double total,
            LocalDateTime fechaPedido) {
        this.idPedido = idPedido;
        this.codigoProducto = codigoProducto;
        this.unidades = unidades;
        this.total = total;
        this.fechaPedido = fechaPedido;
    }

    public Integer getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(Integer idPedido) {
        this.idPedido = idPedido;
    }

    public Integer getCodigoProducto() {
        return codigoProducto;
    }

    public void setCodigoProducto(Integer codigoProducto) {
        this.codigoProducto = codigoProducto;
    }

    public Integer getUnidades() {
        return unidades;
    }

    public void setUnidades(Integer unidades) {
        this.unidades = unidades;
    }

    public Double getTotal() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }

    public LocalDateTime getFechaPedido() {
        return fechaPedido;
    }

    public void setFechaPedido(LocalDateTime fechaPedido) {
        this.fechaPedido = fechaPedido;
    }
}
