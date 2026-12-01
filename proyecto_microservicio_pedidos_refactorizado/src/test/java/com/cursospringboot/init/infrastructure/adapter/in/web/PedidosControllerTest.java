package com.cursospringboot.init.infrastructure.adapter.in.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.cursospringboot.init.application.port.in.AltaPedidoCommand;
import com.cursospringboot.init.application.port.in.AltaPedidoUseCase;
import com.cursospringboot.init.application.port.in.ConsultarPedidosUseCase;
import com.cursospringboot.init.domain.exception.ProductoNoEncontradoException;
import com.cursospringboot.init.domain.exception.StockInsuficienteException;
import com.cursospringboot.init.domain.model.Pedido;

/**
 * Prueba solo el adaptador web: los casos de uso son lambdas (los puertos de
 * entrada tienen un único método), así que no hace falta Spring Boot, ni
 * Mockito ni base de datos.
 */
class PedidosControllerTest {

	private static final String CUERPO_VALIDO = "{\"codigoProducto\":1,\"unidades\":2}";

	private MockMvc mockMvc(ConsultarPedidosUseCase consultar, AltaPedidoUseCase alta) {
		return MockMvcBuilders.standaloneSetup(new PedidosController(consultar, alta))
				.setControllerAdvice(new GlobalExceptionHandler())
				.build();
	}

	@Test
	@DisplayName("GET /pedidos devuelve 200 con los pedidos y los mismos nombres de campo de siempre")
	void listaPedidos() throws Exception {
		Pedido pedido = new Pedido(1, 5, 2, new BigDecimal("20.00"), LocalDateTime.of(2026, 12, 1, 10, 0));
		MockMvc mvc = mockMvc(() -> List.of(pedido), cmd -> pedido);

		String cuerpo = mvc.perform(get("/pedidos"))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();

		assertTrue(cuerpo.contains("\"idPedido\":1"), cuerpo);
		assertTrue(cuerpo.contains("\"codigoProducto\":5"), cuerpo);
		assertTrue(cuerpo.contains("\"unidades\":2"), cuerpo);
	}

	@Test
	@DisplayName("POST /pedidos válido devuelve 200 y pasa al caso de uso solo producto y unidades")
	void altaCorrecta() throws Exception {
		AtomicReference<AltaPedidoCommand> recibido = new AtomicReference<>();
		MockMvc mvc = mockMvc(List::of, cmd -> {
			recibido.set(cmd);
			return new Pedido(1, cmd.codigoProducto(), cmd.unidades(), BigDecimal.TEN,
					LocalDateTime.of(2026, 12, 1, 10, 0));
		});

		mvc.perform(post("/pedidos").contentType(MediaType.APPLICATION_JSON).content(CUERPO_VALIDO))
				.andExpect(status().isOk());

		assertEquals(new AltaPedidoCommand(1, 2), recibido.get());
	}

	@Test
	@DisplayName("POST /pedidos con unidades <= 0 devuelve 400 y no llega al caso de uso")
	void unidadesInvalidas() throws Exception {
		AtomicReference<AltaPedidoCommand> recibido = new AtomicReference<>();
		MockMvc mvc = mockMvc(List::of, cmd -> {
			recibido.set(cmd);
			return null;
		});

		mvc.perform(post("/pedidos").contentType(MediaType.APPLICATION_JSON)
				.content("{\"codigoProducto\":1,\"unidades\":0}"))
				.andExpect(status().isBadRequest());

		assertNull(recibido.get());
	}

	@Test
	@DisplayName("POST /pedidos sin codigoProducto devuelve 400")
	void faltaCodigoProducto() throws Exception {
		MockMvc mvc = mockMvc(List::of, cmd -> null);

		mvc.perform(post("/pedidos").contentType(MediaType.APPLICATION_JSON).content("{\"unidades\":2}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	@DisplayName("Producto inexistente se traduce a 404")
	void productoNoEncontrado() throws Exception {
		MockMvc mvc = mockMvc(List::of, cmd -> {
			throw new ProductoNoEncontradoException(cmd.codigoProducto());
		});

		mvc.perform(post("/pedidos").contentType(MediaType.APPLICATION_JSON).content(CUERPO_VALIDO))
				.andExpect(status().isNotFound());
	}

	@Test
	@DisplayName("Stock insuficiente se traduce a 409")
	void stockInsuficiente() throws Exception {
		MockMvc mvc = mockMvc(List::of, cmd -> {
			throw new StockInsuficienteException(cmd.codigoProducto(), cmd.unidades(), 0);
		});

		mvc.perform(post("/pedidos").contentType(MediaType.APPLICATION_JSON).content(CUERPO_VALIDO))
				.andExpect(status().isConflict());
	}
}
