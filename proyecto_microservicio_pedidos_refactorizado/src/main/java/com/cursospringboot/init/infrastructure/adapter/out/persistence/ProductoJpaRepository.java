package com.cursospringboot.init.infrastructure.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio de Spring Data. Es privado del paquete: solo lo usa el adaptador.
 */
interface ProductoJpaRepository extends JpaRepository<ProductoJpaEntity, Integer> {
}
