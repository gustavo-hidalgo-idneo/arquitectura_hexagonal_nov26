package com.cursospringboot.init.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.cursospringboot.init.domain.exception.DatosPedidoInvalidosException;
import com.cursospringboot.init.domain.exception.ProductoNoEncontradoException;
import com.cursospringboot.init.domain.exception.StockInsuficienteException;
import com.cursospringboot.init.domain.model.Pedido;
import com.cursospringboot.init.domain.model.Producto;
import com.cursospringboot.init.domain.port.in.RegistrarPedidoCommand;
import com.cursospringboot.init.domain.port.out.PedidoRepositoryPort;
import com.cursospringboot.init.domain.port.out.ProductoRepositoryPort;

/**
 * Test unitario puro del núcleo hexagonal (Dominio + Aplicación).
 * Demuestra una de las mayores ventajas de la Arquitectura Hexagonal:
 * se prueba toda la lógica de negocio en memoria sin levantar Spring Boot ni MySQL.
 */
class GestionPedidosServiceTest {

    private InMemoryPedidoRepository pedidoRepository;
    private InMemoryProductoRepository productoRepository;
    private GestionPedidosService service;
    private Clock fixedClock;

    @BeforeEach
    void setUp() {
        pedidoRepository = new InMemoryPedidoRepository();
        productoRepository = new InMemoryProductoRepository();
        fixedClock = Clock.fixed(Instant.parse("2026-12-01T09:00:00Z"), ZoneOffset.UTC);
        service = new GestionPedidosService(pedidoRepository, productoRepository, fixedClock);

        productoRepository.guardar(new Producto(101, "Monitor 27 4K", new BigDecimal("199.99"), 10));
    }

    @Test
    void registrarPedido_conStockSuficiente_calculaTotalYDescuentaStock() {
        RegistrarPedidoCommand command = new RegistrarPedidoCommand(101, 3);

        Pedido creado = service.registrarPedido(command);

        assertNotNull(creado.getIdPedido());
        assertEquals(101, creado.getCodigoProducto());
        assertEquals(3, creado.getUnidades());
        assertEquals(new BigDecimal("599.97"), creado.getTotal());
        assertEquals(LocalDateTime.of(2026, 12, 1, 9, 0), creado.getFechaPedido());

        Producto actualizado = productoRepository.buscarPorCodigo(101).orElseThrow();
        assertEquals(7, actualizado.getStock());
        assertEquals(1, service.consultarTodos().size());
    }

    @Test
    void registrarPedido_conStockInsuficiente_lanzaExcepcionYNoGuardaPedido() {
        RegistrarPedidoCommand command = new RegistrarPedidoCommand(101, 15);

        assertThrows(StockInsuficienteException.class, () -> service.registrarPedido(command));
        assertEquals(0, service.consultarTodos().size());
        assertEquals(10, productoRepository.buscarPorCodigo(101).orElseThrow().getStock());
    }

    @Test
    void registrarPedido_conProductoInexistente_lanzaProductoNoEncontradoException() {
        RegistrarPedidoCommand command = new RegistrarPedidoCommand(999, 1);

        assertThrows(ProductoNoEncontradoException.class, () -> service.registrarPedido(command));
        assertEquals(0, service.consultarTodos().size());
    }

    @Test
    void crearComando_conUnidadesNoPositivas_lanzaDatosPedidoInvalidosException() {
        assertThrows(DatosPedidoInvalidosException.class, () -> new RegistrarPedidoCommand(101, 0));
        assertThrows(DatosPedidoInvalidosException.class, () -> new RegistrarPedidoCommand(101, -2));
    }

    // Dobles de prueba en memoria (Fakes) que implementan los puertos de salida
    private static class InMemoryPedidoRepository implements PedidoRepositoryPort {
        private final List<Pedido> pedidos = new ArrayList<>();
        private int secuenciaId = 1;

        @Override
        public List<Pedido> obtenerTodos() {
            return List.copyOf(pedidos);
        }

        @Override
        public Pedido guardar(Pedido pedido) {
            Pedido persistido = Pedido.reconstruir(
                    secuenciaId++,
                    pedido.getCodigoProducto(),
                    pedido.getUnidades(),
                    pedido.getTotal(),
                    pedido.getFechaPedido());
            pedidos.add(persistido);
            return persistido;
        }
    }

    private static class InMemoryProductoRepository implements ProductoRepositoryPort {
        private final Map<Integer, Producto> productos = new HashMap<>();

        @Override
        public Optional<Producto> buscarPorCodigo(int codigoProducto) {
            return Optional.ofNullable(productos.get(codigoProducto));
        }

        @Override
        public Producto guardar(Producto producto) {
            productos.put(producto.getCodigoProducto(), producto);
            return producto;
        }
    }
}
