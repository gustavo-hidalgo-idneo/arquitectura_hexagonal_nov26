package com.formacion.pedidos.model;

import java.math.BigDecimal;

public record Dinero(BigDecimal cantidad, String moneda) {
	public Dinero {
		if (cantidad == null || cantidad.signum() < 0) {
			throw new IllegalArgumentException(
					"La cantidad no puede ser negativa"
					);
		}


		if (moneda == null || moneda.isBlank()) {
			throw new IllegalArgumentException(
					"La moneda es obligatoria"
					);
		}
	}
}
