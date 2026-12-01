package com.cursospringboot.init.domain.exception;

/**
 * Se lanza cuando los datos de entrada de una entidad o comando violan las invariantes del dominio.
 */
public class DatosPedidoInvalidosException extends DominioException {

    private static final long serialVersionUID = 1L;

    public DatosPedidoInvalidosException(String mensaje) {
        super(mensaje);
    }
}
