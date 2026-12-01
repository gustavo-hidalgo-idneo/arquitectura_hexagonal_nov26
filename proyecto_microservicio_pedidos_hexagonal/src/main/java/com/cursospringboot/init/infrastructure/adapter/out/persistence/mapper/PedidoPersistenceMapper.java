package com.cursospringboot.init.infrastructure.adapter.out.persistence.mapper;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

import com.cursospringboot.init.domain.model.Pedido;
import com.cursospringboot.init.infrastructure.adapter.out.persistence.entity.PedidoJpaEntity;

@Component
public class PedidoPersistenceMapper {

    public Pedido toDomain(PedidoJpaEntity entity) {
        return Pedido.reconstruir(
                entity.getIdPedido(),
                entity.getCodigoProducto(),
                entity.getUnidades(),
                entity.getTotal() != null ? BigDecimal.valueOf(entity.getTotal()) : BigDecimal.ZERO,
                entity.getFechaPedido());
    }

    public PedidoJpaEntity toEntity(Pedido domain) {
        return new PedidoJpaEntity(
                domain.getIdPedido(),
                domain.getCodigoProducto(),
                domain.getUnidades(),
                domain.getTotal().doubleValue(),
                domain.getFechaPedido());
    }
}
