# Backend

Backend REST del proyecto final del curso **Backend con Java Spring Boot** (Talento Tech).
Alumno: Mendez Facundo.

Este proyecto es la migración a Spring Boot de la pre-entrega de consola: el CRUD de productos que antes se manejaba desde un menú ahora se expone como API HTTP con persistencia en base de datos.

## 🚀 Cómo ejecutar

Requiere JDK 17 o superior. El proyecto incluye el Maven Wrapper.

```bash
./mvnw spring-boot:run
```

La API queda disponible en `http://localhost:8080/api/products`.

Para ejecutar los tests:

```bash
./mvnw test
```


## Endpoints

| Método | Ruta | Descripción | Código |
| --- | --- | --- | --- |
| `POST` | `/api/products` | Crear producto | `201` |
| `GET` | `/api/products` | Listar productos | `200` |
| `GET` | `/api/products/{id}` | Buscar por ID | `200` / `404` |
| `PUT` | `/api/products/{id}` | Actualizar producto | `200` / `404` |
| `DELETE` | `/api/products/{id}` | Eliminar producto | `204` / `404` |

Ejemplo de creación:

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Café","price":5000,"stock":30,"category":"Bebida"}'
```

## Estructura

```
src/main/java/com/techlab/backend/
├── config/        # Datos de ejemplo
├── controller/    # Endpoints REST
├── dto/           # Request / Response
├── exception/     # Manejo de errores
├── model/         # Entidad Product
├── repository/    # Acceso a datos
├── service/       # Reglas de negocio
└── util/          # Validaciones
```

## Tecnologías

- Java 17
- Spring Boot 4.2.0 (Web MVC + Data JPA)
- H2 en memoria
- JUnit 6, Mockito, AssertJ, MockMvc
- Maven Wrapper

