package com.cursospringboot.init.domain.exception;

/**
 * Excepción base del núcleo de dominio. No depende de ningún framework externo.
 */
public abstract class DominioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    protected DominioException(String mensaje) {
        super(mensaje);
    }
}
