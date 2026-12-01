package com.cursospringboot.init;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Guardián de la regla de dependencias de la arquitectura hexagonal: las
 * dependencias siempre apuntan hacia dentro (infraestructura -> aplicación ->
 * dominio).
 * <p>
 * Es una comprobación sencilla y sin librerías: revisa los {@code import} de los
 * ficheros fuente. Si el proyecto crece, ArchUnit permite expresar las mismas
 * reglas de forma más robusta (también detecta usos sin import).
 */
class ArquitecturaHexagonalTest {

	private static final String BASE = "com.cursospringboot.init";
	private static final Path FUENTES = Path.of("src/main/java/com/cursospringboot/init");

	@Test
	@DisplayName("El dominio es Java puro: sin frameworks ni dependencias de otras capas")
	void dominioPuro() throws IOException {
		comprobarImports("domain",
				"jakarta.", "org.springframework.", BASE + ".application", BASE + ".infrastructure");
	}

	@Test
	@DisplayName("La aplicación no conoce la infraestructura (ni JPA, ni HTTP, ni Spring Data)")
	void aplicacionSinInfraestructura() throws IOException {
		comprobarImports("application",
				BASE + ".infrastructure", "jakarta.persistence", "org.springframework.data",
				"org.springframework.web", "org.springframework.http");
	}

	@Test
	@DisplayName("Los adaptadores de entrada no dependen de los de salida")
	void entradaNoConoceSalida() throws IOException {
		comprobarImports("infrastructure/adapter/in", BASE + ".infrastructure.adapter.out");
	}

	@Test
	@DisplayName("Los adaptadores de salida no dependen de los de entrada")
	void salidaNoConoceEntrada() throws IOException {
		comprobarImports("infrastructure/adapter/out", BASE + ".infrastructure.adapter.in");
	}

	private void comprobarImports(String subdirectorio, String... prefijosProhibidos) throws IOException {
		Path directorio = FUENTES.resolve(subdirectorio);
		assertTrue(Files.isDirectory(directorio), "No existe el directorio " + directorio.toAbsolutePath());

		List<String> violaciones = new ArrayList<>();
		try (Stream<Path> ficheros = Files.walk(directorio)) {
			for (Path fichero : ficheros.filter(f -> f.toString().endsWith(".java")).toList()) {
				for (String linea : Files.readAllLines(fichero)) {
					String importacion = linea.trim();
					if (!importacion.startsWith("import ")) {
						continue;
					}
					for (String prefijo : prefijosProhibidos) {
						if (importacion.startsWith("import " + prefijo)
								|| importacion.startsWith("import static " + prefijo)) {
							violaciones.add(fichero.getFileName() + " -> " + importacion);
						}
					}
				}
			}
		}
		assertTrue(violaciones.isEmpty(), "Dependencias prohibidas en " + subdirectorio + ": " + violaciones);
	}
}
