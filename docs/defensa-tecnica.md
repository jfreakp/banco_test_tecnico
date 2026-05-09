# Defensa Técnica — Proyecto Banco

## Índice

1. [Resumen ejecutivo](#1-resumen-ejecutivo)
2. [Arquitectura hexagonal](#2-arquitectura-hexagonal)
3. [Backend — Spring Boot](#3-backend--spring-boot)
4. [Frontend — Angular 18](#4-frontend--angular-18)
5. [Base de datos y migraciones](#5-base-de-datos-y-migraciones)
6. [Infraestructura y Docker](#6-infraestructura-y-docker)
7. [Patrones de diseño implementados](#7-patrones-de-diseño-implementados)
8. [Reglas de negocio](#8-reglas-de-negocio)
9. [Pruebas unitarias](#9-pruebas-unitarias)
10. [Extras implementados](#10-extras-implementados)
11. [Preguntas frecuentes en defensa técnica](#11-preguntas-frecuentes-en-defensa-técnica)
12. [Qué estudiar antes de la defensa](#12-qué-estudiar-antes-de-la-defensa)

---

## 1. Resumen ejecutivo

Sistema bancario completo compuesto por tres servicios orquestados con Docker Compose:

| Servicio | Tecnología | Puerto |
|----------|-----------|--------|
| API REST | Spring Boot 3.3 / Java 17 | 8080 |
| Frontend | Angular 18 + Nginx | 4200 |
| Base de datos | PostgreSQL 16 | 5432 |

**Funcionalidades implementadas:**
- CRUD completo de Clientes y Cuentas
- Registro de movimientos (crédito / débito) con validación de reglas de negocio
- Generación de reporte de estado de cuenta (JSON, PDF y Base64)
- Notificaciones en tiempo real vía WebSocket
- Idempotencia en registro de movimientos
- Pruebas unitarias backend (JUnit 5 + MockMvc) y frontend (Jest)

---

## 2. Arquitectura hexagonal

### ¿Por qué arquitectura hexagonal?

La arquitectura hexagonal (también llamada "Ports & Adapters") garantiza que **el dominio de negocio no depende de ningún framework, base de datos ni librería externa**. Esto permite:

- Cambiar la base de datos (PostgreSQL → MongoDB) sin tocar el dominio
- Cambiar el framework web (Spring → Quarkus) sin tocar los casos de uso
- Testear la lógica de negocio en completo aislamiento

### Estructura de módulos Maven

```
apps/api/
├── domain/          → Entidades, excepciones, puertos (interfaces)
├── application/     → Casos de uso (orquestación del dominio)
├── infrastructure/  → Implementaciones: JPA, PDF, WebSocket, eventos
├── web/             → Controllers REST, DTOs, validación, tests
└── bootstrap/       → Main, configuración Spring, Flyway, migraciones
```

### Regla de dependencias

```
web ──→ application ──→ domain
infrastructure ──→ domain
bootstrap ──→ todo
```

**El dominio no importa NADA de los otros módulos.** Esta es la invariante más importante de la arquitectura.

### Ejemplo concreto

```
ClienteRepository   (domain)      ← Puerto / interfaz
    ↑
ClienteRepositoryAdapter (infra)  ← Adaptador / implementación JPA
```

El caso de uso `CrearClienteUseCase` habla con `ClienteRepository` (la interfaz). En runtime, Spring inyecta `ClienteRepositoryAdapter`. El caso de uso no sabe que existe JPA.

---

## 3. Backend — Spring Boot

### Módulo `domain`

Contiene las **entidades de negocio puras** — sin anotaciones JPA, sin anotaciones Spring.

**`Cuenta.java`** — entidad con lógica de negocio interna:
```java
public void debitar(BigDecimal valor, BigDecimal retiradoHoy) {
    if (saldoActual.compareTo(BigDecimal.ZERO) == 0)
        throw new SaldoNoDisponibleException();
    if (saldoActual.compareTo(valor) < 0)
        throw new SaldoNoDisponibleException();
    if (retiradoHoy.add(valor).compareTo(LIMITE_DIARIO_RETIRO) > 0)
        throw new CupoDiarioExcedidoException();
    saldoActual = saldoActual.subtract(valor);
}
```

Las excepciones del dominio (`SaldoNoDisponibleException`, `CupoDiarioExcedidoException`) son **excepciones de negocio**, no HTTP. La capa `web` las convierte en respuestas HTTP.

**`Movimiento.java`** — usa Factory Method estático:
```java
public static Movimiento crear(TipoMovimiento tipo, BigDecimal valorAbsoluto,
                               BigDecimal saldoResultante, String numeroCuenta) {
    BigDecimal valorConSigno = tipo == TipoMovimiento.RETIRO
            ? valorAbsoluto.negate()
            : valorAbsoluto;
    return new Movimiento(null, Instant.now(), tipo, valorConSigno, saldoResultante, numeroCuenta);
}
```

El constructor es privado — la única forma de crear un `Movimiento` es con `crear()`. Esto garantiza que siempre se aplica la lógica del signo.

**`ReportePdfRenderer.java`** — puerto Strategy:
```java
/** Puerto (Strategy pattern): genera PDF a partir de los estados de cuenta. */
public interface ReportePdfRenderer {
    byte[] render(List<EstadoCuenta> estados);
}
```

### Módulo `application`

Contiene los **casos de uso** — orquestan el dominio usando los puertos.

**`RegistrarMovimientoUseCase.java`** — caso de uso más complejo:
1. Busca la cuenta (lanza `NoSuchElementException` si no existe)
2. Calcula cuánto se retiró hoy (consulta al repositorio)
3. Delega la validación de negocio a `Cuenta.debitar()`
4. Guarda la cuenta actualizada
5. Crea y guarda el movimiento
6. Publica un evento de dominio (`MovimientoRegistrado`)

Usa **Java Record** para el comando de entrada:
```java
public record Command(String numeroCuenta, TipoMovimiento tipoMovimiento, BigDecimal valor) {}
```

### Módulo `web`

**DTOs con Bean Validation:**
```java
public record CrearMovimientoRequest(
        @NotBlank String          numeroCuenta,
        @NotNull  TipoMovimiento  tipoMovimiento,
        @NotNull @Positive BigDecimal valor
) {}
```

**`GlobalExceptionHandler.java`** — manejo centralizado con `@RestControllerAdvice`:

| Excepción | HTTP Status | Motivo |
|-----------|-------------|--------|
| `SaldoNoDisponibleException` | 422 Unprocessable Entity | Saldo insuficiente |
| `CupoDiarioExcedidoException` | 422 Unprocessable Entity | Límite diario superado |
| `EntidadConDependenciasException` | 409 Conflict | Eliminar cliente con cuentas o cuenta con movimientos |
| `DatosDuplicadosException` | 409 Conflict | Identificación ya registrada en el sistema |
| `NoSuchElementException` | 404 Not Found | Recurso no existe |
| `IllegalArgumentException` | 400 Bad Request | Datos inválidos |
| `MethodArgumentNotValidException` | 400 Bad Request | Validación de campos fallida |

`DatosDuplicadosException` es lanzada por `ClienteRepositoryAdapter` cuando PostgreSQL retorna el constraint `persona_identificacion_key`. Se captura en la capa de infraestructura y se relanza como excepción de dominio — la capa `web` nunca ve `DataIntegrityViolationException` de Spring.

Responde con **RFC 9457 ProblemDetail** — formato estándar para errores HTTP en APIs REST.

**Idempotencia:** El endpoint `POST /api/movimientos` acepta el header `Idempotency-Key`. Si se reintenta la misma petición con la misma clave, el servidor retorna el resultado cacheado sin volver a ejecutar el movimiento. Evita dobles cargos.

### Módulo `infrastructure`

- **`ClienteRepositoryAdapter`** / **`CuentaRepositoryAdapter`** / **`MovimientoRepositoryAdapter`** — implementan los puertos del dominio usando Spring Data JPA
- **`OpenPdfReporteRenderer`** — implementa `ReportePdfRenderer` usando OpenPDF. Genera tabla con columnas: Fecha, Cliente, N° Cuenta, Tipo, Saldo Inicial, Estado, Movimiento, Saldo Disponible
- **`SpringDomainEventPublisher`** — implementa `DomainEventPublisher` usando `ApplicationEventPublisher` de Spring
- **`WebSocketNotifier`** — escucha el evento `MovimientoRegistrado` y lo publica en `/topic/cuentas/{numeroCuenta}` via STOMP. Usa `@TransactionalEventListener(phase = AFTER_COMMIT)` para publicar DESPUÉS del commit (nunca antes)

### Módulo `bootstrap`

- Clase `BancoApplication` con `@EnableJpaRepositories(basePackages = "com.banco")` y `@EntityScan(basePackages = "com.banco")` — necesarios por la estructura multi-módulo
- Configuración de Flyway para migraciones automáticas
- `UseCaseConfig` — `@Configuration` que declara los beans de casos de uso manualmente (ya que los casos de uso no tienen `@Service`, el dominio no conoce Spring)

---

## 4. Frontend — Angular 18

### Decisiones técnicas

**Componentes standalone** — sin `NgModule`. Cada componente declara sus propias dependencias con `imports: []`.

**Signals y `computed()`** — para filtrado reactivo sin `BehaviorSubject`:
```typescript
busqueda = signal('');
clientes = signal<Cliente[]>([]);

clientesFiltrados = computed(() =>
  this.clientes().filter(c =>
    c.nombre.toLowerCase().includes(this.busqueda().toLowerCase())
  )
);
```

Cuando `busqueda` cambia, `clientesFiltrados` se recalcula automáticamente. El template simplemente lee `clientesFiltrados()`.

**Servicios** con `HttpClient` — inyectados con `inject()` (estilo moderno):
```typescript
private http = inject(HttpClient);
```

**Descarga de PDF** — el servicio retorna un `Observable<Blob>`:
```typescript
descargarPdf(clienteId: string): Observable<Blob> {
  return this.http.get(`/api/reportes/pdf?clienteId=${clienteId}`, {
    responseType: 'blob'
  });
}
```

El componente crea una URL temporal con `URL.createObjectURL(blob)` y dispara la descarga.

### Rutas (app.routes.ts)
```
/clientes     → ClientesPageComponent
/cuentas      → CuentasPageComponent
/movimientos  → MovimientosPageComponent
/reportes     → ReportesPageComponent
```

### Módulos del core

```
src/app/core/
├── models/          → Interfaces TypeScript (Cliente, Cuenta, Movimiento, etc.)
└── services/        → ClienteService, CuentaService, MovimientoService, ReporteService
```

---

## 5. Base de datos y migraciones

### Herramienta: Flyway

Flyway aplica migraciones versionadas automáticamente al arrancar la API. Los scripts están en:
```
apps/api/bootstrap/src/main/resources/db/migration/
├── V1__init_schema.sql   → Creación de tablas
└── V2__seed_data.sql     → Datos iniciales (clientes y cuentas de prueba)
```

**Ventaja:** el esquema es reproducible. Al bajar los contenedores con `npm run down` (que usa `-v` para eliminar volúmenes), la próxima vez que se levanta Flyway recrea todo desde cero.

### Modelo de datos

```
persona (base)
  └── cliente (herencia, joined table — @Inheritance JOINED)
        └── cuenta (FK cliente_id)
              └── movimiento (FK numero_cuenta)

idempotency_key (tabla independiente para idempotencia)
```

**Herencia JPA `JOINED`:** `PersonaEntity` tiene los campos comunes (nombre, genero, edad, identificacion, direccion, telefono). `ClienteEntity` agrega `clienteId`, `contrasena`, `estado` y tiene FK a `persona`.

### Script `BaseDatos.sql`

Entregable que consolida el esquema completo más datos de prueba en un solo archivo ejecutable directamente en PostgreSQL.

---

## 6. Infraestructura y Docker

### Docker Compose (`infra/compose/docker-compose.yml`)

Levanta tres servicios en orden con health checks:

1. **`db`** — PostgreSQL 16, healthcheck con `pg_isready`
2. **`api`** — Spring Boot, espera a que `db` esté `healthy` (condición `depends_on`)
3. **`web`** — Angular compilado servido por Nginx, proxy a la API

**Comando único para levantar todo:**
```bash
npm run up
```

### Dockerfile del frontend (`apps/web/Dockerfile`)

Build multi-stage:
- **Stage 1** (`node`): instala dependencias con `pnpm` y compila `ng build`
- **Stage 2** (`nginx`): copia el `dist/` compilado, imagen final liviana (~20 MB)

### Proxy en desarrollo

`proxy.conf.json` redirige `/api/*` → `http://localhost:8080/api/*` cuando se corre con `pnpm start`. No se necesita cambiar ninguna URL entre desarrollo y producción.

---

## 7. Patrones de diseño implementados

### 1. Repository (Ports & Adapters)

**Dónde:** `ClienteRepository`, `CuentaRepository`, `MovimientoRepository` en `domain`.

**Cómo funciona:**
- El dominio define la interfaz (el puerto)
- La infraestructura implementa la interfaz (el adaptador)
- Spring inyecta la implementación en runtime

**Por qué:** el caso de uso no sabe que existe JPA. Si mañana migras a un ORM diferente o a un servicio externo, solo cambias el adaptador.

### 2. Strategy

**Dónde:** `ReportePdfRenderer` (puerto en dominio) + `OpenPdfReporteRenderer` (implementación en infraestructura).

**Cómo funciona:** la interfaz define el contrato `render(List<EstadoCuenta>)`. La implementación concreta usa OpenPDF. Podría existir un `ITextReporteRenderer` o `JasperReporteRenderer` sin cambiar nada del dominio ni del controller.

**Por qué:** desacopla el mecanismo de generación del PDF de la lógica que lo solicita.

### 3. Factory Method

**Dónde:** `Movimiento.crear()`, `Cuenta.crear()`, `Cliente.crear()`.

**Cómo funciona:** constructor privado + método estático de fábrica público. El método aplica invariantes antes de construir el objeto.

**Por qué:** garantiza que nunca exista un `Movimiento` sin signo aplicado correctamente, ni una `Cuenta` con saldo negativo inicial.

### 4. Adapter

**Dónde:** todos los `*RepositoryAdapter` en infrastructure.

**Cómo funciona:** convierte entre `ClienteEntity` (modelo JPA) y `Cliente` (modelo de dominio). El dominio nunca ve anotaciones JPA.

### 5. Command (patrón de comando)

**Dónde:** `RegistrarMovimientoUseCase.Command` (Java Record).

**Cómo funciona:** encapsula todos los parámetros del caso de uso en un objeto inmutable.

### 6. Observer / Event-Driven

**Dónde:** `DomainEventPublisher` + `MovimientoRegistrado` + `WebSocketNotifier`.

**Cómo funciona:**
1. `RegistrarMovimientoUseCase` publica `MovimientoRegistrado` después de guardar
2. Spring lo enruta a `WebSocketNotifier.onMovimientoRegistrado()`
3. `@TransactionalEventListener(phase = AFTER_COMMIT)` garantiza que el evento solo se procesa si el commit fue exitoso

**Por qué:** desacopla el registro del movimiento de la notificación. El caso de uso no sabe que existe WebSocket.

---

## 8. Reglas de negocio

### Clientes

| Regla | Dónde se valida | Respuesta |
|-------|----------------|-----------|
| ID autogenerado (CLI001, CLI002…) | `ClienteRepositoryAdapter.siguienteClienteId()` | Se asigna automáticamente, el usuario no lo ingresa |
| Identificación duplicada | `ClienteRepositoryAdapter.guardar()` → constraint PostgreSQL | 409 "La identificación ingresada ya está registrada" |
| Cliente con cuentas no se puede eliminar | `EliminarClienteUseCase` | 409 "Operación no permitida" |

### Movimientos

| Regla | Dónde se valida | Respuesta |
|-------|----------------|-----------|
| Saldo cero → no se puede retirar | `Cuenta.debitar()` | 422 "Saldo no disponible" |
| Saldo insuficiente | `Cuenta.debitar()` | 422 "Saldo no disponible" |
| Retiros > $1000/día | `Cuenta.debitar()` + suma del día | 422 "Cupo diario Excedido" |
| Valor de retiro debe ser positivo | `Cuenta.debitar()` | 400 "Solicitud inválida" |
| Valor de depósito debe ser positivo | `Cuenta.acreditar()` | 400 "Solicitud inválida" |
| Cuenta con movimientos no se puede eliminar | `EliminarCuentaUseCase` | 409 "Operación no permitida" |

### Por qué los movimientos no tienen edición ni eliminación

Los movimientos son registros de hechos financieros ya ocurridos. Por diseño, el sistema no expone operaciones de edición ni eliminación sobre ellos por las siguientes razones:

1. **Trazabilidad e integridad del historial.** Cada movimiento representa una transacción real. Modificarlos o eliminarlos rompería el historial contable y haría imposible auditar el estado de una cuenta en un punto del tiempo.

2. **Consistencia del saldo.** El saldo actual de una cuenta se deriva de la suma de todos sus movimientos. Si se elimina un movimiento, el saldo quedaría inconsistente con la historia real de transacciones.

3. **Principio de inmutabilidad financiera.** En sistemas bancarios y contables, los errores se corrigen mediante movimientos compensatorios (un depósito que revierta un retiro incorrecto), no borrando el registro original. Esto garantiza que siempre exista evidencia completa.

4. **Protección contra fraude.** Permitir eliminar movimientos abriría una vía para manipular el historial y ocultar transacciones fraudulentas.

La operación permitida sobre movimientos es únicamente la creación (`POST /api/movimientos`). La consulta (`GET`) es de solo lectura.

---

### Por qué la validación está en el dominio y no en el controller

Porque la regla "no retirar si saldo es cero" es una **regla de negocio**, no una regla de presentación. Si mañana hay un worker por batch que también registra movimientos, la regla se respeta automáticamente porque va por el mismo caso de uso.

### Almacenamiento del valor

El request llega con valor positivo siempre. El dominio aplica el signo:
- Crédito → se guarda positivo
- Débito → se guarda negativo (`valorAbsoluto.negate()`)

El saldo disponible se calcula correctamente sin necesidad de distinguir tipo al sumar.

### Cupo diario

`RegistrarMovimientoUseCase` consulta `movimientoRepository.totalRetiradoHoy(numeroCuenta, inicioDia)` antes de llamar a `cuenta.debitar()`. Pasa el total ya retirado hoy como parámetro. El dominio suma el nuevo valor y compara contra $1000.

---

## 9. Pruebas unitarias

### Backend (JUnit 5 + MockMvc)

**`ClienteControllerTest`** — prueba la capa web en aislamiento:

| Test | Qué verifica |
|------|-------------|
| `listar_devuelve_lista_de_clientes` | GET /api/clientes retorna 200 + JSON correcto |
| `obtener_cliente_inexistente_devuelve_404` | GET /api/clientes/CLI999 retorna 404 |
| `crear_cliente_valida_campos_requeridos` | POST con body vacío retorna 400 |
| `crear_cliente_exitoso_devuelve_201` | POST con datos válidos retorna 201 + cliente |

**`MovimientoControllerTest`:**

| Test | Qué verifica |
|------|-------------|
| `listar_movimientos_devuelve_lista` | GET /api/movimientos retorna 200 |
| `registrar_sin_body_devuelve_400` | POST sin body retorna 400 |
| `registrar_movimiento_exitoso_devuelve_201` | POST válido retorna 201 + movimiento |

**Herramientas:**
- `@WebMvcTest` — levanta solo la capa web, sin contexto completo de Spring
- `@MockBean` — simula los casos de uso y repositorios
- `MockMvc` — ejecuta requests HTTP sin servidor real
- `jsonPath()` — verifica campos específicos del JSON de respuesta

### Frontend (Jest + jest-preset-angular)

**`cliente.service.spec.ts`:**

| Test | Qué verifica |
|------|-------------|
| `listar` | GET /api/clientes, retorna lista |
| `crear` | POST /api/clientes, retorna cliente creado |
| `eliminar` | DELETE /api/clientes/:id, completa sin error |

**`movimiento.service.spec.ts`:**

| Test | Qué verifica |
|------|-------------|
| `listar` | GET /api/movimientos, retorna lista |
| `registrar exitoso` | POST /api/movimientos, retorna movimiento |
| `propaga error 422` | Error de saldo/cupo llega al suscriptor |

**Herramientas:**
- `HttpClientTestingModule` — intercepta llamadas HTTP
- `HttpTestingController` — controla qué respuesta simular
- `TestBed` — contenedor de inyección de dependencias para tests Angular

---

## 10. Extras implementados

Estos ítems **no estaban explícitos** en el enunciado pero se implementaron para demostrar buenas prácticas:

| Extra | Detalle |
|-------|---------|
| **Lambdas / Stream API** | `GlobalExceptionHandler` usa streams para concatenar mensajes de validación: `.map().reduce()` |
| **Java Records** | `RegistrarMovimientoUseCase.Command`, DTOs de request (`CrearMovimientoRequest`) |
| **Eventos de dominio** | `MovimientoRegistrado`, publicado con `ApplicationEventPublisher` |
| **WebSocket (STOMP)** | Notificación en tiempo real al registrar un movimiento |
| **Idempotencia** | Header `Idempotency-Key` en `POST /api/movimientos` |
| **RFC 9457 ProblemDetail** | Respuestas de error estructuradas según estándar HTTP |
| **OpenAPI / Swagger** | Documentación automática en `/swagger-ui.html` |
| **Flyway** | Migraciones versionadas y reproducibles |
| **Multi-stage Docker** | Imagen de producción del frontend liviana con Nginx |
| **ArchitectureTest** | (estructura preparada) para verificar reglas de capas con ArchUnit |

---

## 11. Preguntas frecuentes en defensa técnica

### Arquitectura

**P: ¿Por qué usaste arquitectura hexagonal y no MVC clásico?**

R: MVC mezcla responsabilidades — el controller termina orquestando lógica de negocio. Con hexagonal, el controller solo traduce HTTP → comando → HTTP. La lógica de negocio vive en el dominio. Esto hace que el dominio sea testeable sin Spring y sin base de datos.

**P: ¿Qué es un puerto y qué es un adaptador?**

R: Un puerto es una interfaz que define lo que el dominio necesita (ejemplo: `CuentaRepository`). Un adaptador es la implementación concreta (ejemplo: `CuentaRepositoryAdapter` que usa JPA). Spring inyecta el adaptador donde el dominio espera el puerto.

**P: ¿Por qué los casos de uso no tienen `@Service`?**

R: Porque el dominio no conoce Spring. Los casos de uso son clases Java puras. `UseCaseConfig` es una clase `@Configuration` en `bootstrap` que crea los beans manualmente con `@Bean`. Esto mantiene el dominio libre de dependencias del framework.

---

### Spring Boot

**P: ¿Qué hace `@RestControllerAdvice`?**

R: Centraliza el manejo de excepciones para todos los controllers. Sin él, cada controller necesitaría su propio try/catch. Con él, basta lanzar la excepción desde el dominio y el handler la convierte en la respuesta HTTP correcta.

**P: ¿Qué es `ProblemDetail` y por qué lo usaste?**

R: Es el formato estándar RFC 9457 (antes RFC 7807) para errores HTTP en APIs REST. Spring Boot 3+ lo soporta de forma nativa. Retorna un JSON con campos `title`, `detail`, `status`. Es más informativo que retornar solo un string.

**P: ¿Qué es `@TransactionalEventListener(phase = AFTER_COMMIT)`?**

R: Un listener de eventos que se ejecuta después de que la transacción hizo commit exitosamente. Si el commit falla, el evento no se procesa. En WebSocket, esto garantiza que nunca se notifica a los clientes de un movimiento que finalmente no se persistió.

**P: ¿Por qué usaste `@EnableJpaRepositories` y `@EntityScan` en la clase main?**

R: Porque el proyecto es multi-módulo Maven. Spring Boot por defecto escanea solo el paquete de la clase main. Las entidades JPA y los repositories están en módulos separados (infrastructure, domain). Estas anotaciones le dicen a Spring dónde buscar en todo el classpath.

**P: ¿Cómo funciona la idempotencia?**

R: El cliente incluye un UUID en el header `Idempotency-Key`. El servidor guarda en tabla `idempotency_key` la clave junto con el resultado. Si llega la misma clave, retorna el resultado guardado sin re-ejecutar el movimiento. Evita dobles cobros cuando la red falla y el cliente reintenta.

---

### Base de datos

**P: ¿Por qué Flyway y no Liquibase?**

R: Ambas hacen lo mismo. Flyway usa SQL puro (más legible, sin XML/YAML). Para este proyecto, SQL puro es suficiente y más directo.

**P: ¿Qué es herencia `JOINED` en JPA?**

R: `@Inheritance(strategy = InheritanceType.JOINED)` crea una tabla por clase. `persona` tiene los campos base, `cliente` tiene los campos adicionales y una FK a `persona`. Al consultar un cliente, JPA hace un JOIN automático. Alternativas: `SINGLE_TABLE` (todo en una tabla, columnas null) o `TABLE_PER_CLASS` (datos duplicados).

**P: ¿Por qué el valor del movimiento se guarda con signo negativo para débito?**

R: Para simplificar reportes y saldos. Al sumar todos los movimientos de una cuenta se obtiene el saldo neto directamente, sin necesidad de distinguir tipo en la consulta SQL. `SELECT SUM(valor) FROM movimiento WHERE numero_cuenta = ?` da el saldo.

---

### Angular

**P: ¿Qué son los Signals en Angular 18?**

R: Son una primitiva reactiva nueva en Angular (estable desde v17). Un `signal()` es un valor observable. `computed()` deriva un valor de otros signals y se recalcula automáticamente cuando cambia algún signal del que depende. Son más eficientes que `BehaviorSubject` porque Angular puede rastrear exactamente qué parte del DOM necesita actualizarse.

**P: ¿Qué diferencia hay entre `signal()` y `BehaviorSubject`?**

R: `BehaviorSubject` es RxJS — necesitas `.subscribe()`, `.next()`, `async pipe`. `signal()` es nativo de Angular — lectura con `()`, escritura con `.set()`. Para casos simples de estado en componentes, los signals son más simples y no requieren desuscripción.

**P: ¿Por qué usaste Jest en lugar de Karma/Jasmine?**

R: Jest corre en Node.js sin abrir un browser real. Es más rápido, tiene mejor output de errores, y es el estándar en el ecosistema React/Node que la mayoría de equipos ya conoce. `jest-preset-angular` adapta Jest para que entienda templates y decoradores de Angular.

**P: ¿Qué hace `HttpClientTestingModule`?**

R: Reemplaza `HttpClient` en tests por una versión que no hace requests HTTP reales. `HttpTestingController` permite verificar qué URLs se llamaron y con qué datos, y simular respuestas. Así los tests son deterministas y no dependen de que la API esté corriendo.

---

### Docker

**P: ¿Qué es un build multi-stage en Docker?**

R: Un Dockerfile con múltiples `FROM`. El primer stage (`node`) instala dependencias y compila. El segundo stage (`nginx`) solo copia el resultado compilado. La imagen final no incluye `node_modules` ni el código fuente TypeScript — solo los archivos estáticos. Resultado: imagen ~20 MB en lugar de ~800 MB.

**P: ¿Por qué `depends_on` con `condition: service_healthy`?**

R: `depends_on` por defecto solo espera a que el contenedor esté "started", no a que el servicio esté listo. La API intentaría conectarse a Postgres antes de que este acepte conexiones. Con `condition: service_healthy`, Docker espera a que el healthcheck de Postgres pase (`pg_isready`) antes de arrancar la API.

---

### Patrones de diseño

**P: ¿Qué patrones de diseño implementaste?**

R: Repository (puertos del dominio), Strategy (ReportePdfRenderer), Factory Method (Cuenta.crear(), Movimiento.crear()), Adapter (todos los *RepositoryAdapter), Command (RegistrarMovimientoUseCase.Command), Observer/Event-Driven (DomainEventPublisher + WebSocketNotifier).

**P: ¿Cuál es la diferencia entre Repository y DAO?**

R: DAO (Data Access Object) es específico de la persistencia — cada método es una consulta SQL/JPA. Repository en DDD habla el lenguaje del dominio — `buscarPorId`, `guardar`, `listar`. Además, en arquitectura hexagonal el Repository es una interfaz en el dominio; el DAO sería la implementación en infraestructura.

---

### Reportes

**P: ¿Qué es el formato Base64 en el reporte?**

R: Es el PDF del estado de cuenta convertido a una cadena de texto. En lugar de descargar un archivo binario, el endpoint `/api/reportes/estado-cuenta/base64` devuelve el mismo PDF representado como texto, por ejemplo: `JVBERi0xLjQKJeL...`. Esto es útil cuando necesitas enviar un PDF dentro de un JSON o integrarlo con sistemas externos que no aceptan archivos binarios — por ejemplo, en el body de una petición a una API de terceros o en un campo de un formulario. El enunciado lo requería explícitamente, por eso se implementaron tres formatos: JSON (`/estado-cuenta`), PDF descargable (`/estado-cuenta/pdf`) y Base64 (`/estado-cuenta/base64`).

---

### Reglas de negocio

**P: ¿Por qué los movimientos no se pueden editar ni eliminar?**

R: Porque los movimientos representan hechos financieros ya ocurridos. Eliminarlos o modificarlos rompería la trazabilidad del historial, generaría inconsistencias en el saldo de la cuenta y abriría una vía para manipular transacciones. En sistemas bancarios, los errores se corrigen con movimientos compensatorios — un depósito que revierta un retiro incorrecto — nunca borrando el registro original. Esta es una decisión de diseño deliberada que garantiza integridad y auditabilidad.

**P: ¿Dónde está la validación del límite diario de retiros?**

R: En dos lugares:
1. `RegistrarMovimientoUseCase.ejecutar()` consulta `movimientoRepository.totalRetiradoHoy()` y pasa el resultado a `cuenta.debitar()`
2. `Cuenta.debitar()` hace `retiradoHoy.add(valor).compareTo(LIMITE_DIARIO_RETIRO) > 0` y lanza la excepción

La consulta al repositorio es responsabilidad del caso de uso; la comparación es responsabilidad del dominio.

**P: ¿Qué pasa si dos requests llegan al mismo tiempo intentando retirar?**

R: El comentario en `RegistrarMovimientoUseCase` indica que `CuentaEntity` debería usar `@Version` para optimistic locking. Con `@Version`, JPA lanza `OptimisticLockException` si dos transacciones actualizan la misma fila simultáneamente. La segunda transacción fallaría y el cliente reintentaría.

---

## 12. Qué estudiar antes de la defensa

### Prioridad alta (muy probable que pregunten)

- [ ] **Arquitectura hexagonal** — saber explicar las capas con sus nombres y las reglas de dependencia
- [ ] **Spring Boot DI** — `@Bean`, `@Component`, `@Service`, `@RestController`, inyección por constructor
- [ ] **JPA básico** — `@Entity`, `@Id`, `@ManyToOne`, `@OneToMany`, `@Column`, queries con Spring Data
- [ ] **REST HTTP** — códigos de estado (200, 201, 400, 404, 422), métodos (GET, POST, PUT, DELETE)
- [ ] **Reglas de negocio** — saber explicar cómo se valida cada una sin mirar el código
- [ ] **Patrones**: Repository, Strategy, Factory Method — definición + dónde está en el proyecto

### Prioridad media

- [ ] **Docker Compose** — qué hace cada sección (`services`, `depends_on`, `healthcheck`, `volumes`)
- [ ] **Flyway** — para qué sirve, cómo nombrar migraciones (V1__, V2__), qué pasa si una falla
- [ ] **Bean Validation** — `@NotBlank`, `@NotNull`, `@Positive`, `@Valid` en controllers
- [ ] **`@RestControllerAdvice`** — cómo funciona, por qué centraliza el manejo de errores
- [ ] **Angular Signals** — `signal()`, `computed()`, `set()`, diferencia con BehaviorSubject
- [ ] **Jest básico** — `describe`, `it`, `expect`, `beforeEach`, mocks

### Prioridad baja (si preguntan sobre extras)

- [ ] **WebSocket / STOMP** — protocolo sobre HTTP, topics, subscripciones
- [ ] **`@TransactionalEventListener`** — fases (BEFORE_COMMIT, AFTER_COMMIT, AFTER_ROLLBACK)
- [ ] **Idempotencia** — concepto, implementación con tabla de claves
- [ ] **RFC 9457 ProblemDetail** — formato estándar de errores HTTP
- [ ] **OpenAPI/Swagger** — cómo se genera automáticamente con `springdoc-openapi`
- [ ] **Build multi-stage Docker** — concepto, ventajas de imagen final pequeña

### Frases para arrancar respuestas

Cuando no recuerdas el detalle exacto:

- *"Lo implementé en [archivo/clase], déjame explicarte el concepto..."*
- *"La idea detrás de eso es..."*
- *"Lo que garantiza esto en el proyecto es que..."*

### Lo más importante

Conoce profundamente estas 3 cosas:

1. **El flujo de un retiro de punta a punta:** request HTTP → controller → caso de uso → dominio → repositorio → evento → WebSocket
2. **Por qué el dominio no tiene anotaciones Spring ni JPA**
3. **Cómo se distinguen las capas y por qué cada clase está donde está**

Si puedes explicar esas tres cosas con fluidez, puedes responder el 90% de las preguntas que te hagan.
