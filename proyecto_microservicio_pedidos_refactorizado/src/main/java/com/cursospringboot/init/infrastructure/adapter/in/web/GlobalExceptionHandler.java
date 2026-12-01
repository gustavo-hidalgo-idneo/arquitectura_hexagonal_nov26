package com.cursospringboot.init.infrastructure.adapter.in.web;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.cursospringboot.init.domain.exception.ProductoNoEncontradoException;
import com.cursospringboot.init.domain.exception.StockInsuficienteException;

/**
 * Traduce las excepciones del dominio a respuestas HTTP. Es el único sitio que
 * sabe qué código HTTP corresponde a cada error de negocio, de modo que el
 * dominio y la aplicación no necesitan conocer HTTP.
 */
@RestControllerAdvice
class GlobalExceptionHandler {

	@ExceptionHandler(ProductoNoEncontradoException.class)
	ProblemDetail productoNoEncontrado(ProductoNoEncontradoException ex) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
		problema.setTitle("Producto no encontrado");
		return problema;
	}

	@ExceptionHandler(StockInsuficienteException.class)
	ProblemDetail stockInsuficiente(StockInsuficienteException ex) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
		problema.setTitle("Stock insuficiente");
		return problema;
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	ProblemDetail peticionInvalida(MethodArgumentNotValidException ex) {
		Map<String, String> errores = new LinkedHashMap<>();
		ex.getBindingResult().getFieldErrors()
				.forEach(error -> errores.put(error.getField(), error.getDefaultMessage()));

		ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
				"La petición contiene datos no válidos");
		problema.setTitle("Petición inválida");
		problema.setProperty("errores", errores);
		return problema;
	}
}
