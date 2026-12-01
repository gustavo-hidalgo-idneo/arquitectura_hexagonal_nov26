package com.cursospringboot.init.infrastructure.adapter.out.persistence.mapper;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

import com.cursospringboot.init.domain.model.Producto;
import com.cursospringboot.init.infrastructure.adapter.out.persistence.entity.ProductoJpaEntity;

@Component
public class ProductoPersistenceMapper {

    public Producto toDomain(ProductoJpaEntity entity) {
        return new Producto(
                entity.getCodigoProducto(),
                entity.getProducto(),
                entity.getPrecio() != null ? BigDecimal.valueOf(entity.getPrecio()) : BigDecimal.ZERO,
                entity.getStock() != null ? entity.getStock() : 0);
    }

    public ProductoJpaEntity toEntity(Producto domain) {
        return new ProductoJpaEntity(
                domain.getCodigoProducto(),
                domain.getNombre(),
                domain.getPrecioUnitario().doubleValue(),
                domain.getStock());
    }
}
