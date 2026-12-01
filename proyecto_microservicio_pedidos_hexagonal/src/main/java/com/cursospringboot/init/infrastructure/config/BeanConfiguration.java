package com.cursospringboot.init.infrastructure.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import com.cursospringboot.init.application.service.GestionPedidosService;
import com.cursospringboot.init.domain.port.out.PedidoRepositoryPort;
import com.cursospringboot.init.domain.port.out.ProductoRepositoryPort;

/**
 * Configuración de ensamblaje (Wiring) de la arquitectura hexagonal.
 * Conecta los puertos de salida con el servicio de aplicación puro y aplica soporte transaccional.
 */
@Configuration
public class BeanConfiguration {

    @Bean
    public Clock systemClock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public TransactionalPedidosUseCaseDecorator pedidosUseCase(
            PedidoRepositoryPort pedidoRepositoryPort,
            ProductoRepositoryPort productoRepositoryPort,
            Clock systemClock,
            PlatformTransactionManager transactionManager) {
        GestionPedidosService pureService = new GestionPedidosService(
                pedidoRepositoryPort,
                productoRepositoryPort,
                systemClock);
        return new TransactionalPedidosUseCaseDecorator(pureService, transactionManager);
    }
}
