package com.cursospringboot.init.infrastructure.config;

import java.util.List;

import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cursospringboot.init.application.service.GestionPedidosService;
import com.cursospringboot.init.domain.model.Pedido;
import com.cursospringboot.init.domain.port.in.ConsultarPedidosUseCase;
import com.cursospringboot.init.domain.port.in.RegistrarPedidoCommand;
import com.cursospringboot.init.domain.port.in.RegistrarPedidoUseCase;

/**
 * Decorador transaccional de infraestructura que ejecuta los casos de uso dentro de transacciones
 * atómicas usando TransactionTemplate, manteniendo GestionPedidosService y el dominio 100% puros.
 */
public class TransactionalPedidosUseCaseDecorator implements ConsultarPedidosUseCase, RegistrarPedidoUseCase {

    private final GestionPedidosService delegate;
    private final TransactionTemplate readOnlyTx;
    private final TransactionTemplate writeTx;

    public TransactionalPedidosUseCaseDecorator(
            GestionPedidosService delegate,
            PlatformTransactionManager transactionManager) {
        this.delegate = delegate;
        this.readOnlyTx = new TransactionTemplate(transactionManager);
        this.readOnlyTx.setReadOnly(true);
        this.writeTx = new TransactionTemplate(transactionManager);
    }

    @Override
    public List<Pedido> consultarTodos() {
        return readOnlyTx.execute(status -> delegate.consultarTodos());
    }

    @Override
    public Pedido registrarPedido(RegistrarPedidoCommand command) {
        return writeTx.execute(status -> delegate.registrarPedido(command));
    }
}
