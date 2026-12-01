El microservicio mantiene intacta la compatibilidad con el entorno Maven/Spring Boot, el esquema MySQL (tiendavirtual en el puerto 3307) y los endpoints HTTP en el puerto 7000, reorganizando por completo su diseño interno bajo el patrón Puertos y Adaptadores (Arquitectura Hexagonal).

1. Diagnóstico: Principios rotos y defectos del proyecto original
El código de partida presentaba problemas estructurales de diseño y errores funcionales críticos en tiempo de ejecución:

Violación del Principio de Inversión de Dependencias (DIP): PedidosServiceImpl dependía directamente de interfaces de infraestructura de Spring Data JPA (PedidosDao y ProductosDao que extendían JpaRepository), acoplando las reglas de negocio al motor de base de datos relacional.

Violación del Principio de Responsabilidad Única (SRP) y exposición de entidades JPA: La clase Pedido actuaba simultáneamente como tabla de base de datos (@Entity), objeto de negocio y contrato JSON de entrada/salida en PedidosController (@RequestBody Pedido). Esto acoplaba la API REST al esquema físico de tablas y abría una vulnerabilidad de Mass Assignment (un cliente externo podía enviar un idPedido, fechaPedido o total manipulados).

Modelo de Dominio Anémico y ausencia de validaciones de negocio: Pedido y Producto eran meros contenedores de getters/setters. En altaPedido no se comprobaba que unidades > 0 ni que hubiera stock suficiente, permitiendo pedidos de unidades negativas o dejando el inventario en números negativos.

Bug crítico de persistencia y falta de atomicidad transaccional: PedidosServiceImpl.altaPedido carecía de @Transactional y modificaba el stock en memoria (producto.setStock(...)) después de guardar el pedido sin invocar productosDao.save(producto). Al no existir una transacción activa que ejecutara el dirty checking de Hibernate, el descuento de stock podía perderse o dejar la base de datos inconsistente ante cualquier fallo intermedio.

Defecto de instanciación JPA en Producto: La entidad Producto definía un constructor con parámetros pero omitía el constructor sin argumentos exigido por la especificación Jakarta Persistence, provocando fallos de reflexión en Hibernate al recuperar registros.

Antipatrón de manejo de excepciones (Exception Swallowing): Se invocaba .get() directamente sobre un Optional sin verificar existencia y se envolvía todo el método en un catch (Exception ex) genérico con ex.printStackTrace() devolviendo boolean. Cualquier caída de MySQL, NullPointerException o falta de stock se ocultaba bajo el mismo código 409 CONFLICT.

Inyección por campo e imprecisión monetaria: El uso de @Autowired sobre atributos de paquete dificultaba los tests unitarios sin contenedor Spring, y el cálculo del importe con double (unidades * precio) exponía el sistema a errores de redondeo en coma flotante IEEE-754.

2. Nueva estructura en Arquitectura Hexagonal
El código se ha dividido en tres anillos concéntricos donde todas las dependencias apuntan hacia adentro (hacia el dominio):

com.cursospringboot.init
├── Application.java
├── domain                                      # NÚCLEO DE DOMINIO (Java puro, sin Spring ni JPA)
│   ├── exception                               # Excepciones semánticas del negocio
│   │   ├── DominioException.java
│   │   ├── DatosPedidoInvalidosException.java
│   │   ├── ProductoNoEncontradoException.java
│   │   └── StockInsuficienteException.java
│   ├── model                                   # Entidades ricas con lógica e invariantes
│   │   ├── Pedido.java
│   │   └── Producto.java
│   └── port
│       ├── in                                  # Puertos Primarios (Casos de Uso + Commands)
│       │   ├── ConsultarPedidosUseCase.java
│       │   ├── RegistrarPedidoCommand.java
│       │   └── RegistrarPedidoUseCase.java
│       └── out                                 # Puertos Secundarios (Contratos de persistencia)
│           ├── PedidoRepositoryPort.java
│           └── ProductoRepositoryPort.java
├── application                                 # CAPA DE APLICACIÓN (Orquestación en Java puro)
│   └── service
│       └── GestionPedidosService.java
└── infrastructure                              # INFRAESTRUCTURA (Adaptadores y configuración Spring)
    ├── adapter
    │   ├── in/web                              # Adaptador Primario REST
    │   │   ├── PedidoRestController.java
    │   │   ├── GlobalExceptionHandler.java
    │   │   ├── dto/ (CrearPedidoRequest, PedidoResponse)
    │   │   └── mapper/PedidoWebMapper.java
    │   └── out/persistence                     # Adaptador Secundario JPA/MySQL
    │       ├── PedidoPersistenceAdapter.java
    │       ├── ProductoPersistenceAdapter.java
    │       ├── entity/ (PedidoJpaEntity, ProductoJpaEntity)
    │       ├── mapper/ (PedidoPersistenceMapper, ProductoPersistenceMapper)
    │       └── repository/ (SpringDataPedidoRepository, SpringDataProductoRepository)
    └── config                                  # Ensamblaje de Beans y Transaccionalidad
        ├── BeanConfiguration.java
        └── TransactionalPedidosUseCaseDecorator.java


3. Detalle y justificación de los cambios realizados
A. Núcleo de Dominio Rico e Independiente (domain)
Eliminación total de frameworks: Ninguna clase de domain ni de application importa paquetes org.springframework.* ni jakarta.persistence.*.

Encapsulación de reglas de negocio (Principio Tell, Don't Ask):

Producto valida su código, nombre, precio no negativo y stock inicial. Incorpora los métodos de negocio descontarStock(int unidades) —que verifica unidades positivas y lanza StockInsuficienteException si el inventario no alcanza— y calcularImportePara(int unidades) operando con BigDecimal y redondeo HALF_UP a 2 decimales.

Pedido protege su construcción mediante el método factoría Pedido.crearNuevo(producto, unidades, fechaActual), garantizando que nunca pueda existir en memoria un pedido con unidades inválidas o con un total incoherente respecto al producto.

Segregación de Puertos (ISP + DIP):

Puertos de entrada (domain.port.in): Se separa la lectura (ConsultarPedidosUseCase) de la escritura (RegistrarPedidoUseCase, que recibe el record autovalidado RegistrarPedidoCommand), aplicando el Principio de Segregación de Interfaces (ISP) y bases de CQS.

Puertos de salida (domain.port.out): PedidoRepositoryPort y ProductoRepositoryPort definen en términos del dominio qué operaciones necesita el negocio, invirtiendo la dependencia frente a la base de datos.

B. Capa de Aplicación Pura y Testeable (application)
GestionPedidosService: Orquesta el flujo de los casos de uso mediante inyección por constructor con atributos private final y un objeto java.time.Clock inyectable (lo que permite fijar la fecha/hora exacta en los tests unitarios en lugar de acoplarse a LocalDateTime.now()).

En registrarPedido, busca el producto a través de ProductoRepositoryPort (lanzando ProductoNoEncontradoException si no existe), delega en el dominio la creación del pedido y el descuento de stock, y persiste explícitamente tanto el producto actualizado como el nuevo pedido.

C. Adaptador Primario Web / REST (infrastructure.adapter.in.web)
DTOs inmutables (record) y PedidoWebMapper:

CrearPedidoRequest acepta únicamente codigoProducto y unidades, impidiendo que un cliente externo inyecte idPedido, total o fechaPedido.

PedidoResponse conserva los nombres exactos de propiedades JSON (idPedido, codigoProducto, unidades, total, fechaPedido) para mantener compatibilidad con cualquier cliente frontend existente.

Gestión centralizada de errores HTTP (GlobalExceptionHandler): Mediante @RestControllerAdvice y el estándar RFC 9457 (ProblemDetail nativo de Spring), cada excepción del dominio se traduce al código HTTP semánticamente correcto sin ensuciar el controlador ni el servicio con bloques try-catch:

Situación de negocio	                            Excepción de dominio	            Respuesta HTTP
Unidades <= 0, código inválido o campos nulos	    DatosPedidoInvalidosException	    400 Bad Request
El codigoProducto no existe en catálogo	            ProductoNoEncontradoException	    404 Not Found
Unidades solicitadas mayores al stock actual	    StockInsuficienteException	        409 Conflict
Alta completada con éxito	                        —	                                201 Created


D. Adaptador Secundario de Persistencia y Configuración (infrastructure.adapter.out.persistence y config)
Separación de entidades JPA: PedidoJpaEntity y ProductoJpaEntity encapsulan las anotaciones @Entity, @Table y @Column respetando los nombres exactos de las columnas de MySQL, e incluyen el constructor protegido vacío requerido por Hibernate.

Adaptadores y Mappers: PedidoPersistenceAdapter y ProductoPersistenceAdapter implementan los puertos de salida delegando en SpringDataPedidoRepository y SpringDataProductoRepository y convirtiendo entre entidades JPA y modelos de dominio.

Transaccionalidad desacoplada (TransactionalPedidosUseCaseDecorator + BeanConfiguration): En lugar de contaminar GestionPedidosService con @Service y @Transactional, BeanConfiguration ensambla el servicio puro y lo envuelve con TransactionalPedidosUseCaseDecorator apoyado en TransactionTemplate. Así, el descuento de stock en productos y el alta en pedidos se ejecutan en una única transacción atómica con rollback automático ante cualquier excepción de dominio.

Tests unitarios instantáneos (GestionPedidosServiceTest): Se incluye en src/test/java una batería JUnit 5 con adaptadores In-Memory que verifica el cálculo exacto con BigDecimal, la actualización de stock y todas las excepciones de negocio en milisegundos sin necesidad de levantar Spring ni tener MySQL en ejecución.