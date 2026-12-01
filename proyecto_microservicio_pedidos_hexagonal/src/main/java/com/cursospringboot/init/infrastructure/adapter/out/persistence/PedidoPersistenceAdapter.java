package com.cursospringboot.init.infrastructure.adapter.out.persistence;

import java.util.List;

import org.springframework.stereotype.Component;

import com.cursospringboot.init.domain.model.Pedido;
import com.cursospringboot.init.domain.port.out.PedidoRepositoryPort;
import com.cursospringboot.init.infrastructure.adapter.out.persistence.entity.PedidoJpaEntity;
import com.cursospringboot.init.infrastructure.adapter.out.persistence.mapper.PedidoPersistenceMapper;
import com.cursospringboot.init.infrastructure.adapter.out.persistence.repository.SpringDataPedidoRepository;

/**
 * Adaptador secundario de persistencia que implementa PedidoRepositoryPort usando Spring Data JPA.
 */
@Component
public class PedidoPersistenceAdapter implements PedidoRepositoryPort {

    private final SpringDataPedidoRepository springDataPedidoRepository;
    private final PedidoPersistenceMapper mapper;

    public PedidoPersistenceAdapter(
            SpringDataPedidoRepository springDataPedidoRepository,
            PedidoPersistenceMapper mapper) {
        this.springDataPedidoRepository = springDataPedidoRepository;
        this.mapper = mapper;
    }

    @Override
    public List<Pedido> obtenerTodos() {
        return springDataPedidoRepository.findAll()
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Pedido guardar(Pedido pedido) {
        PedidoJpaEntity entityGuardada = springDataPedidoRepository.save(mapper.toEntity(pedido));
        return mapper.toDomain(entityGuardada);
    }
}
