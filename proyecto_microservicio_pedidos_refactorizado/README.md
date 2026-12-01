Ya tengo el panorama completo del proyecto. Antes de diseñar, compruebo qué herramientas tengo para poder compilar y probar lo que genere.

Te dejo el proyecto refactorizado en `05_proyecto_microservicio_pedidos_refactorizado.zip`. No pude ejecutar `mvn test` porque en mi entorno no hay Maven ni acceso a Maven Central, así que la capa Spring y JPA no está probada contra las librerías reales (detalle al final).

### **1\. Qué estaba mal en el original**

| Problema | Por qué importa |
| ----- | ----- |
| `Pedido` es a la vez entidad JPA, modelo de negocio y JSON de la API | El cliente podía enviar `idPedido`, `total` o `fechaPedido`. Con un id existente, `save()` hace *merge* y **sobrescribe un pedido ajeno**. |
| El servicio depende de `PedidosDao` (Spring Data) | Viola la inversión de dependencias: la lógica de negocio no se puede probar sin base de datos. |
| Sin `@Transactional`, y el `producto.setStock(...)` ocurre después del `save` sin guardar el producto | Según leo el código, **el stock nunca se persistía**. |
| `Producto` no tiene constructor sin argumentos | JPA lo exige. Muy probablemente el alta ya fallaba, y el `catch (Exception)` lo ocultaba. |
| `try/catch` genérico, `printStackTrace()` y retorno `boolean` | Cualquier fallo se convertía en un 409 sin explicación. |
| Sin validación: `Optional.get()` sin comprobar, unidades negativas, stock insuficiente | Con unidades negativas el total salía negativo y el stock *subía*. |
| `double` para dinero, `@Autowired` en campos, lógica (total, stock) en el servicio | Modelo anémico y código frágil. |

### **2\. Nueva estructura**

```
com.cursospringboot.init
├── domain/                  ← el "centro": Java puro, cero frameworks
│   ├── model/               Pedido, Producto (records inmutables con las reglas de negocio)
│   └── exception/           ProductoNoEncontrado, StockInsuficiente
├── application/             ← casos de uso
│   ├── port/in/             AltaPedidoUseCase, ConsultarPedidosUseCase, AltaPedidoCommand
│   ├── port/out/            PedidoRepositoryPort, ProductoRepositoryPort
│   └── service/             AltaPedidoService, ConsultarPedidosService
└── infrastructure/          ← adaptadores (todo lo que "toca" el mundo exterior)
    ├── adapter/in/web/      PedidosController, GlobalExceptionHandler, DTOs
    ├── adapter/out/persistence/   entidades JPA, repos Spring Data, mappers, adaptadores
    └── config/              ClockConfig
```

**Regla de dependencias:** `infrastructure → application → domain`. Nunca al revés. El dominio no sabe que existen Spring, JPA ni HTTP. La aplicación define *qué necesita* mediante interfaces (puertos) y la infraestructura las *implementa* (adaptadores).

| Original | Ahora |
| ----- | ----- |
| `model/Pedido` | `domain/Pedido` (negocio), `PedidoJpaEntity` (BD), `AltaPedidoRequest` / `PedidoResponse` (API) |
| `model/Producto` | `domain/Producto` \+ `ProductoJpaEntity` |
| `dao/*Dao` | `*JpaRepository` (privados del paquete) detrás de `*RepositoryPort` |
| `PedidosService` \+ `Impl` | Dos casos de uso (`AltaPedidoUseCase`, `ConsultarPedidosUseCase`) con un servicio cada uno |
| `PedidosController` | Adaptador web \+ `GlobalExceptionHandler` |

### **3\. Cambios por capa**

**Dominio.** Las reglas que estaban dispersas en el servicio ahora viven en los objetos:

* `Producto.descontarStock(n)` lanza `StockInsuficienteException` y devuelve un producto nuevo (inmutable).  
* `Producto.calcularImporte(n)` usa `BigDecimal`.  
* `Pedido.nuevo(...)` calcula el total. Quien llama ya no decide total, fecha ni id.

**Aplicación.** El servicio solo orquesta, sin lógica de negocio:

java

```java
Producto producto = productoRepository.buscarPorCodigo(cmd.codigoProducto())
        .orElseThrow(() -> new ProductoNoEncontradoException(cmd.codigoProducto()));
Producto actualizado = producto.descontarStock(cmd.unidades());   // regla en el dominio
Pedido pedido = Pedido.nuevo(producto, cmd.unidades(), LocalDateTime.now(clock));
productoRepository.guardar(actualizado);
return pedidoRepository.guardar(pedido);
```

Es `@Transactional`, así que pedido y stock se confirman juntos o no se confirma ninguno. Inyecto un `Clock` en vez de llamar a `LocalDateTime.now()` para poder fijar la hora en los tests.

**Infraestructura.**

* *Entrada:* el controlador solo traduce HTTP a casos de uso. El `@RestControllerAdvice` es el único sitio que sabe que "producto inexistente" es 404 y "sin stock" es 409\. `AltaPedidoRequest` acepta solo `codigoProducto` y `unidades`, con validación.  
* *Salida:* `PedidoJpaEntity` y `ProductoJpaEntity` conservan los mismos nombres de campo que antes. Con tu `PhysicalNamingStrategyStandardImpl` esos nombres son los de columna, así que el esquema no cambia. Los adaptadores traducen dominio ↔ entidad con mappers, y nada fuera del paquete ve tipos JPA.

### **4\. Cambios de comportamiento**

Un refactor puro no cambia el comportamiento. Aquí hay cambios deliberados, que son correcciones:

* **El stock ahora se descuenta de verdad**, y se rechaza el pedido si no hay suficiente.  
* **Códigos de error precisos:** 400 (datos inválidos), 404 (producto inexistente), 409 (sin stock). Antes todo era 409\.  
* **Sin cambios en lo demás:** `GET /pedidos` devuelve los mismos campos y `POST` correcto sigue respondiendo 200 sin cuerpo.  
* `total` y `precio` pasan de `Double` a `BigDecimal`. En el JSON verás `76.50` en vez de `76.5`, que es numéricamente igual.  
* `pom.xml`: añadí `spring-boot-starter-validation`.

### **5\. Decisiones y compromisos**

* Puse `@Service` y `@Transactional` en la capa de aplicación por pragmatismo. Es una dependencia mínima de Spring y la más habitual. La alternativa más pura es envolver el caso de uso con un decorador transaccional en infraestructura.  
* Valido en dos sitios a propósito: Bean Validation en el DTO da un 400 claro, y el dominio protege sus invariantes aunque mañana lo invoque otro adaptador (por ejemplo, una cola de mensajes).  
* Añadí `ArquitecturaHexagonalTest`, que falla si alguien importa Spring o JPA en el dominio, o infraestructura en la aplicación. Es una comprobación simple de imports. Si el proyecto crece, ArchUnit hace lo mismo con más robustez.

### **6\. Qué verifiqué y qué no**

* Compilé **todo el código de producción** con `javac -source 17 -Xlint:all` sin errores ni *warnings*, pero contra *stubs* mínimos de las anotaciones de Spring y JPA. Eso valida mis tipos y mi sintaxis, no la API real de Spring Boot 4\.  
* Ejecuté los **18 tests** de dominio, aplicación y arquitectura con un mini-ejecutor propio, no con JUnit real. También rompí el código a propósito de cuatro formas, y los tests detectaron las cuatro.  
* **No pude ejecutar:** `PedidosControllerTest` (necesita `MockMvc` real; solo comprobé el tipado de sus lambdas), la aplicación contra MySQL, ni el cableado real de Spring/JPA.  
* `ApplicationTests` queda intacto y, como antes, necesita MySQL en `localhost:3307`.

Lo primero que haría es un `./mvnw test`. Si algo falla en la parte Spring, pásame el error y lo ajusto.

### **7\. Siguientes pasos que no toqué**

* **Concurrencia:** dos pedidos simultáneos del último producto pueden pasar a la vez. Se arregla con bloqueo pesimista (sin cambiar el esquema) o con `@Version` (requiere una columna nueva).  
* Mantuve `@CrossOrigin("*")` por compatibilidad, pero conviene restringirlo en producción.  
* `root/root` está en `application.properties`; mejor usar variables de entorno.  
* El `pom.xml` importa el BOM de Spring Cloud sin usarlo.  
* Un test de integración del adaptador de persistencia con Testcontainers/MySQL.

