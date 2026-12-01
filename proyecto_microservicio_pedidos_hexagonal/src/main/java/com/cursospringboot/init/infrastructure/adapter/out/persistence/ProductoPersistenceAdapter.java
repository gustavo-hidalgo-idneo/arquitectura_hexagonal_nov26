package com.cursospringboot.init.infrastructure.adapter.out.persistence;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.cursospringboot.init.domain.model.Producto;
import com.cursospringboot.init.domain.port.out.ProductoRepositoryPort;
import com.cursospringboot.init.infrastructure.adapter.out.persistence.entity.ProductoJpaEntity;
import com.cursospringboot.init.infrastructure.adapter.out.persistence.mapper.ProductoPersistenceMapper;
import com.cursospringboot.init.infrastructure.adapter.out.persistence.repository.SpringDataProductoRepository;

/**
 * Adaptador secundario de persistencia que implementa ProductoRepositoryPort usando Spring Data JPA.
 */
@Component
public class ProductoPersistenceAdapter implements ProductoRepositoryPort {

    private final SpringDataProductoRepository springDataProductoRepository;
    private final ProductoPersistenceMapper mapper;

    public ProductoPersistenceAdapter(
            SpringDataProductoRepository springDataProductoRepository,
            ProductoPersistenceMapper mapper) {
        this.springDataProductoRepository = springDataProductoRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Producto> buscarPorCodigo(int codigoProducto) {
        return springDataProductoRepository.findById(codigoProducto)
                .map(mapper::toDomain);
    }

    @Override
    public Producto guardar(Producto producto) {
        ProductoJpaEntity entityActualizada = springDataProductoRepository.save(mapper.toEntity(producto));
        return mapper.toDomain(entityActualizada);
    }
}
