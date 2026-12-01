package com.cursospringboot.init.infrastructure.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Expone el reloj del sistema como bean. Así los casos de uso reciben el
 * {@link Clock} por constructor en lugar de llamar a {@code LocalDateTime.now()},
 * y los tests pueden fijar la hora.
 */
@Configuration(proxyBeanMethods = false)
public class ClockConfig {

	@Bean
	public Clock clock() {
		return Clock.systemDefaultZone();
	}
}
