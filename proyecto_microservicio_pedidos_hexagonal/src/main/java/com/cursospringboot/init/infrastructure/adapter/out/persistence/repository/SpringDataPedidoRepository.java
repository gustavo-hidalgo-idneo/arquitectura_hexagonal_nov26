package com.cursospringboot.init.infrastructure.adapter.out.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cursospringboot.init.infrastructure.adapter.out.persistence.entity.PedidoJpaEntity;

public interface SpringDataPedidoRepository extends JpaRepository<PedidoJpaEntity, Integer> {
}
