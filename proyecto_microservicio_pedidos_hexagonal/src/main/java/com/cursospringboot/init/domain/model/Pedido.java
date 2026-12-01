package com.cursospringboot.init.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Objects;

import com.cursospringboot.init.domain.exception.DatosPedidoInvalidosException;

/**
 * Entidad rica de dominio que representa un Pedido y garantiza su consistencia desde su creación.
 */
public class Pedido {

    private final Integer idPedido;
    private final int codigoProducto;
    private final int unidades;
    private final BigDecimal total;
    private final LocalDateTime fechaPedido;

    private Pedido(
            Integer idPedido,
            int codigoProducto,
            int unidades,
            BigDecimal total,
            LocalDateTime fechaPedido) {
        if (codigoProducto <= 0) {
            throw new DatosPedidoInvalidosException("El código de producto del pedido debe ser mayor que cero.");
        }
        if (unidades <= 0) {
            throw new DatosPedidoInvalidosException("Las unidades del pedido deben ser mayores que cero.");
        }
        if (total == null || total.compareTo(BigDecimal.ZERO) < 0) {
            throw new DatosPedidoInvalidosException("El importe total del pedido no puede ser nulo ni negativo.");
        }
        if (fechaPedido == null) {
            throw new DatosPedidoInvalidosException("La fecha del pedido es obligatoria.");
        }
        this.idPedido = idPedido;
        this.codigoProducto = codigoProducto;
        this.unidades = unidades;
        this.total = total.setScale(2, RoundingMode.HALF_UP);
        this.fechaPedido = fechaPedido;
    }

    /**
     * Factoría de dominio: crea un nuevo pedido a partir de un producto existente,
     * descontando su stock y calculando el importe total de forma consistente.
     */
    public static Pedido crearNuevo(Producto producto, int unidades, LocalDateTime fechaActual) {
        if (producto == null) {
            throw new DatosPedidoInvalidosException("El producto es obligatorio para crear un pedido.");
        }
        producto.descontarStock(unidades);
        BigDecimal importeTotal = producto.calcularImportePara(unidades);
        return new Pedido(
                null,
                producto.getCodigoProducto(),
                unidades,
                importeTotal,
                fechaActual != null ? fechaActual : LocalDateTime.now());
    }

    /**
     * Reconstruye una instancia de Pedido ya persistida desde un adaptador de infraestructura.
     */
    public static Pedido reconstruir(
            Integer idPedido,
            int codigoProducto,
            int unidades,
            BigDecimal total,
            LocalDateTime fechaPedido) {
        return new Pedido(idPedido, codigoProducto, unidades, total, fechaPedido);
    }

    public Integer getIdPedido() {
        return idPedido;
    }

    public int getCodigoProducto() {
        return codigoProducto;
    }

    public int getUnidades() {
        return unidades;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public LocalDateTime getFechaPedido() {
        return fechaPedido;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pedido that)) return false;
        return Objects.equals(idPedido, that.idPedido);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idPedido);
    }
}
