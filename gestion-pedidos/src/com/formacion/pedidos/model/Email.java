package com.formacion.pedidos.model;

public record Email(String valor) {
	public Email {
        if (valor == null || !valor.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException(
                "El email no es válido"
            );
        }
    }
}

