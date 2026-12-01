package com.cursospringboot.init.infrastructure.adapter.in.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.cursospringboot.init.domain.exception.DatosPedidoInvalidosException;
import com.cursospringboot.init.domain.exception.ProductoNoEncontradoException;
import com.cursospringboot.init.domain.exception.StockInsuficienteException;

/**
 * Traduce las excepciones semánticas del dominio a respuestas HTTP estándar (RFC 9457 ProblemDetail),
 * eliminando bloques try-catch genéricos y códigos de estado ambiguos.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DatosPedidoInvalidosException.class)
    public ProblemDetail handleDatosInvalidos(DatosPedidoInvalidosException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Datos de pedido inválidos");
        return problem;
    }

    @ExceptionHandler(ProductoNoEncontradoException.class)
    public ProblemDetail handleProductoNoEncontrado(ProductoNoEncontradoException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Producto no encontrado");
        return problem;
    }

    @ExceptionHandler(StockInsuficienteException.class)
    public ProblemDetail handleStockInsuficiente(StockInsuficienteException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Conflicto de stock insuficiente");
        return problem;
    }
}
