# Banco Monorepo

Sistema bancario compuesto por:

- **API** — Spring Boot 3.3 / Java 17+ (arquitectura hexagonal, módulos Maven)
- **Web** — Angular 18 (standalone, signals)
- **DB** — PostgreSQL 16

---

## Requisitos previos

| Herramienta | Versión mínima |
|-------------|---------------|
| Docker Desktop | 24+ |
| Docker Compose | v2 (incluido en Docker Desktop) |
| Java 17 | (solo para desarrollo local de la API) |
| Maven 3.9+ | (solo para desarrollo local de la API) |
| Node 20 + pnpm | (solo para desarrollo local del frontend) |

---

## Levantar todo con Docker (recomendado)

Desde la raíz del monorepo:

```bash
npm run up
```

> `npm run up` ejecuta internamente:
> `docker compose -f infra/compose/docker-compose.yml up --build`

Los tres servicios se levantan en orden:

1. **db** — PostgreSQL en `localhost:5432`
2. **api** — Spring Boot en `localhost:8080` (espera a que db esté healthy)
3. **web** — Angular servido por Nginx en `localhost:4200`

### Bajar y limpiar volúmenes

```bash
npm run down
```

> Usar `down` (con `-v`) elimina también el volumen de Postgres. La próxima vez que levantes, Flyway vuelve a aplicar las migraciones desde cero.

---

## URLs disponibles

| Servicio | URL |
|----------|-----|
| Frontend | http://localhost:4200 |
| API REST | http://localhost:8080/api |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| API Docs (OpenAPI) | http://localhost:8080/api-docs |
| Health check | http://localhost:8080/actuator/health |

---

## Desarrollo local (sin Docker)

### 1. Base de datos

Levanta solo Postgres con Docker:

```bash
docker compose -f infra/compose/docker-compose.yml up db -d
```

O crea la base manualmente en un PostgreSQL local:

```sql
CREATE USER banco WITH PASSWORD 'banco';
CREATE DATABASE banco OWNER banco;
```

### 2. API (Spring Boot)

```bash
cd apps/api
mvn clean install -DskipTests
mvn spring-boot:run -pl bootstrap
```

Variables de entorno por defecto (configuradas en `application.yml`):

```
DB_HOST=localhost
DB_PORT=5432
DB_NAME=banco
DB_USER=banco
DB_PASS=banco
PORT=8080
```

### 3. Frontend (Angular)

```bash
cd apps/web
pnpm install
pnpm start    # ng serve con proxy al API en :8080
```

El proxy en desarrollo redirige `/api/*` → `http://localhost:8080/api/*` automáticamente (configurado en `proxy.conf.json`).

---

## Colección Postman

El archivo de colección está en:

```
docs/Banco API.postman_collection.json
```

### Cómo importar

1. Abre **Postman**
2. Clic en **Import** (arriba a la izquierda)
3. Arrastra el archivo o navega hasta él
4. La colección **"Banco API"** aparecerá con todos los endpoints listos

La variable `{{base}}` apunta a `http://localhost:8080/api`. Puedes cambiarla en **Variables** de la colección si cambias el puerto.

### Endpoints incluidos

| Módulo | Operaciones |
|--------|-------------|
| Clientes | Listar, Obtener, Crear, Actualizar (PUT/PATCH), Eliminar |
| Cuentas | Listar, Obtener, Crear, Eliminar |
| Movimientos | Listar, Por cuenta, Depósito, Retiro |
| Reportes | Estado de cuenta (JSON), Descarga PDF, Base64 |

---

## Funcionalidades del frontend

| Módulo | Operaciones disponibles |
|--------|------------------------|
| Clientes | Listar, Crear, Editar, Eliminar, Búsqueda rápida |
| Cuentas | Listar, Crear, Eliminar, Búsqueda rápida |
| Movimientos | Listar, Registrar (depósito/retiro), Búsqueda rápida |
| Reportes | Consulta por cliente y rango de fechas, Descargar PDF / JSON / Base64 |

---

## Reglas de negocio implementadas

| Regla | Comportamiento |
|-------|---------------|
| ID de cliente | Se genera automáticamente en formato `CLI001`, `CLI002`, … (no lo ingresa el usuario) |
| Identificación duplicada | No se puede registrar la misma cédula dos veces → `409 "Datos duplicados"` |
| Crédito (depósito) | Valor positivo, suma al saldo |
| Débito (retiro) | Valor positivo en request, se almacena negativo, resta al saldo |
| Saldo en cero | Retiro bloqueado → `422 "Saldo no disponible"` |
| Saldo insuficiente | Retiro bloqueado → `422 "Saldo no disponible"` |
| Cupo diario | Retiros > $1000/día bloqueados → `422 "Cupo diario Excedido"` |
| Cliente con cuentas | No se puede eliminar → `409 "Operación no permitida"` |
| Cuenta con movimientos | No se puede eliminar → `409 "Operación no permitida"` |
| Movimientos | No se pueden editar ni eliminar (inmutabilidad financiera) |

---

## Pruebas unitarias

### Backend (JUnit 5 + MockMvc)

```bash
cd apps/api
mvn test
```

Tests incluidos:
- `ClienteControllerTest` — listar, obtener 404, validación de campos, crear exitoso
- `MovimientoControllerTest` — listar, registrar sin body, registrar exitoso
- `ArchitectureTest` — validaciones de capas hexagonales (domain ↛ infrastructure, etc.)

### Frontend (Jest)

```bash
cd apps/web
pnpm install
pnpm test           # correr tests una vez
pnpm test:watch     # modo watch
pnpm test:coverage  # con reporte de cobertura
```

Tests incluidos:
- `cliente.service.spec.ts` — listar, crear, eliminar
- `movimiento.service.spec.ts` — listar, registrar exitoso, propagar error 422

---

## Estructura del proyecto

```
banco/
├── BaseDatos.sql                        # Script completo de BD
├── apps/
│   ├── api/                             # Spring Boot (hexagonal)
│   │   ├── domain/                      # Entidades, excepciones y puertos
│   │   ├── application/                 # Casos de uso
│   │   ├── infrastructure/              # JPA, PDF, WebSocket, adapters
│   │   ├── web/                         # Controllers REST, DTOs, validación
│   │   └── bootstrap/                   # Main, application.yml, migraciones Flyway
│   └── web/                             # Angular 18
│       ├── src/app/core/                # Servicios, modelos y tests Jest
│       └── src/app/features/            # Clientes, Cuentas, Movimientos, Reportes
├── docs/
│   ├── banco-api.postman_collection.json
│   └── defensa-tecnica.md
├── infra/
│   ├── compose/docker-compose.yml
│   └── docker/Dockerfile
└── packages/
```

---

## Variables de entorno (Docker Compose)

| Variable | Valor por defecto |
|----------|------------------|
| `DB_HOST` | `db` |
| `DB_PORT` | `5432` |
| `DB_NAME` | `banco` |
| `DB_USER` | `banco` |
| `DB_PASS` | `banco` |
| `PORT` | `8080` |
