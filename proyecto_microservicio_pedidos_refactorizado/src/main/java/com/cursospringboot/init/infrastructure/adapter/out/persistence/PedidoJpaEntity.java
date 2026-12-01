package com.cursospringboot.init.infrastructure.adapter.out.persistence;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Representación de un pedido en la tabla {@code pedidos}.
 * <p>
 * Es un detalle de la persistencia: el resto de la aplicación nunca la ve, solo
 * trabaja con {@code domain.model.Pedido}. Los nombres de los campos coinciden
 * con los de la entidad original porque, con la estrategia de nombres
 * configurada en application.properties, son también los nombres de columna.
 */
@Entity
@Table(name = "pedidos")
public class PedidoJpaEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer idPedido;
	private Integer codigoProducto;
	private Integer unidades;
	private BigDecimal total;
	private LocalDateTime fechaPedido;

	/** Requerido por JPA. */
	protected PedidoJpaEntity() {
	}

	PedidoJpaEntity(Integer idPedido, Integer codigoProducto, Integer unidades, BigDecimal total,
			LocalDateTime fechaPedido) {
		this.idPedido = idPedido;
		this.codigoProducto = codigoProducto;
		this.unidades = unidades;
		this.total = total;
		this.fechaPedido = fechaPedido;
	}

	Integer getIdPedido() {
		return idPedido;
	}

	Integer getCodigoProducto() {
		return codigoProducto;
	}

	Integer getUnidades() {
		return unidades;
	}

	BigDecimal getTotal() {
		return total;
	}

	LocalDateTime getFechaPedido() {
		return fechaPedido;
	}
}
