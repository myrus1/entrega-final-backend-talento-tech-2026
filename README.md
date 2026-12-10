# Backend — E-commerce Talento Tech

Backend REST del proyecto final del curso **Backend con Java Spring Boot** (Talento Tech).
Alumno: Mendez Facundo.

API de e-commerce con **CRUD de productos** y **gestión de pedidos**: valida stock, calcula
totales, descuenta inventario y expone el historial de pedidos por usuario. Persiste en
**PostgreSQL** y se ejecuta con **Docker Compose**.

## Enlaces 
Repositorio Frontend: https://github.com/myrus1/proyecto-curso-react

## Stack

- Java 21 en ejecución (el proyecto compila con `release` 17)
- Spring Boot 4.2.0 (Web MVC, Data JPA, Bean Validation)
- PostgreSQL 16
- Docker + Docker Compose
- H2 para tests
- JUnit 6, Mockito, AssertJ, MockMvc
- Maven Wrapper

## Variables de entorno

Copiar `.env.example` a `.env` y ajustar los valores. El archivo `.env` está ignorado por git.

| Variable | Descripción | Ejemplo |
| --- | --- | --- |
| `POSTGRES_DB` | Nombre de la base usada por el contenedor | `techlab` |
| `POSTGRES_USER` | Usuario de PostgreSQL | `techlab` |
| `POSTGRES_PASSWORD` | Contraseña de PostgreSQL | `change_me` |
| `DB_URL` | JDBC de conexión de la aplicación (ejecución local) | `jdbc:postgresql://localhost:5433/techlab` |
| `DB_USERNAME` | Usuario que usa la aplicación | `techlab` |
| `DB_PASSWORD` | Contraseña que usa la aplicación | `change_me` |
| `APP_CORS_ALLOWED_ORIGINS` | Orígenes permitidos para CORS, separados por coma | `http://localhost:3000` |

```bash
cp .env.example .env
```

## Cómo ejecutar

### Con Docker Compose (recomendado)

Levanta PostgreSQL y la API juntos:

```bash
cp .env.example .env
docker compose up --build
```

La API queda disponible en `http://localhost:8080`. Los datos de PostgreSQL se guardan en el
volumen `postgres-data`.

> **Puerto de PostgreSQL:** el contenedor publica la base en el puerto **5433** del host
> (`"5433:5432"`) para no chocar con un PostgreSQL local que ya esté usando el `5432`. La API
> dentro de Docker se sigue conectando por la red interna a `db:5432`, así que este cambio no la
> afecta.

Para detener los servicios:

```bash
docker compose down
```

Para detenerlos y borrar también los datos:

```bash
docker compose down -v
```

### En local, con PostgreSQL en Docker

```bash
docker compose up -d db
./mvnw spring-boot:run
```

Si se ejecuta fuera de Docker, la aplicación usa los valores de `DB_URL`, `DB_USERNAME` y
`DB_PASSWORD` (o sus defaults de desarrollo). Requiere JDK 17 o superior.

Con el mapeo actual de Docker Compose, la base queda expuesta en `localhost:5433`, por eso
`.env.example` define:

```properties
DB_URL=jdbc:postgresql://localhost:5433/techlab
```

Si preferís usar el puerto estándar `5432`, cambiá el mapeo en `docker-compose.yml` a
`"5432:5432"` y ajustá `DB_URL` en consecuencia. Si ya tenés un PostgreSQL local en el `5432`,
dejá el mapeo en `5433` para evitar el conflicto.

### Tests

```bash
./mvnw test
```

Los tests usan H2 en memoria con el perfil `test`, por lo que no necesitan PostgreSQL ni Docker.

## Endpoints

### Productos

| Método | Ruta | Descripción | Códigos |
| --- | --- | --- | --- |
| `POST` | `/api/productos` | Crear producto | `201` + `Location`, `400` |
| `GET` | `/api/productos` | Listar productos | `200` |
| `GET` | `/api/productos/{id}` | Buscar por id | `200`, `404` |
| `PUT` | `/api/productos/{id}` | Actualizar producto | `200`, `404`, `400` |
| `DELETE` | `/api/productos/{id}` | Eliminar producto | `204`, `404`, `409` |

### Pedidos

| Método | Ruta | Descripción | Códigos |
| --- | --- | --- | --- |
| `POST` | `/api/pedidos` | Crear pedido y descontar stock | `201` + `Location`, `400`, `404` |
| `GET` | `/api/pedidos` | Listar pedidos | `200` |
| `GET` | `/api/pedidos/{id}` | Buscar pedido por id | `200`, `404` |
| `PATCH` | `/api/pedidos/{id}/estado` | Cambiar estado del pedido | `200`, `400`, `404` |
| `GET` | `/api/usuarios/{userId}/pedidos` | Historial de pedidos del usuario | `200` |

### Estados de un pedido

`PENDING` (inicial), `CONFIRMED`, `SHIPPED`, `DELIVERED`, `CANCELLED`.

### Ejemplos

Crear un producto:

```bash
curl -X POST http://localhost:8080/api/productos \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Notebook Pro",
    "price": 120000,
    "stock": 15,
    "category": "Computación",
    "description": "Notebook de alto rendimiento con 16 GB de RAM y 512 GB SSD.",
    "imageUrl": "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?auto=format&fit=crop&w=800&q=80"
  }'
```

Crear un pedido:

```bash
curl -X POST http://localhost:8080/api/pedidos \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 5,
    "items": [
      { "productId": 1, "quantity": 2 },
      { "productId": 2, "quantity": 1 }
    ]
  }'
```

Consultar el historial de un usuario:

```bash
curl http://localhost:8080/api/usuarios/5/pedidos
```

Cambiar el estado de un pedido:

```bash
curl -X PATCH http://localhost:8080/api/pedidos/1/estado \
  -H "Content-Type: application/json" \
  -d '{"status": "CONFIRMED"}'
```

## Reglas de negocio

- `name` y `category` de un producto no pueden estar vacíos.
- `price` y `stock` de un producto no pueden ser negativos.
- Un pedido debe tener un `userId` positivo y al menos un producto.
- La cantidad de cada línea debe ser mayor a cero y no puede superar el stock disponible.
- No se permiten productos duplicados dentro de un pedido.
- Al crear un pedido se descuenta el stock y se guarda el precio del momento de la compra.
- No se puede eliminar un producto que ya forma parte de un pedido: devuelve `409 Conflict`.
- Los errores se devuelven con un formato único: `timestamp`, `status`, `error`, `message`, `path`.

## Estructura

```
src/main/java/com/techlab/backend/
├── config/        # Datos de ejemplo y configuración de CORS
├── controller/    # Endpoints REST de productos y pedidos
├── dto/           # Request / Response (records)
├── exception/     # Excepciones y manejo centralizado de errores
├── model/         # Entidades JPA (Product, Order, OrderItem) y OrderStatus
├── repository/    # Acceso a datos
├── service/       # Reglas de negocio
└── util/          # Validaciones reutilizables
```

`DataSeeder` carga 8 productos de ejemplo si la base está vacía (no se ejecuta en el perfil `test`).

## Checklist del proyecto final

- [ ] CRUD completo de productos
- [ ] Registro de pedidos con varios productos
- [ ] Validación y descuento de stock
- [ ] Historial de pedidos por usuario
- [ ] Manejo centralizado de errores con códigos HTTP correctos
- [ ] Persistencia en PostgreSQL
- [ ] Ejecución con Docker Compose
- [ ] Variables de entorno documentadas y `.env` fuera de git
- [ ] Tests automatizados (servicio, controlador y repositorio)
- [ ] README con instrucciones de ejecución y endpoints
