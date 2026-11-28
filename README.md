# backend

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

## 📋 Checklist de la pre-entrega

### ⚙️ Funcionamiento
- [x] El proyecto compila y se ejecuta sin errores
- [x] La API responde en todos los endpoints del CRUD
- [x] Los datos de ejemplo se cargan al iniciar

### 🔄 CRUD de Productos
- [x] **Crear:** `POST /api/products` agrega un producto con ID único
- [x] **Listar:** `GET /api/products` devuelve todos los productos
- [x] **Buscar:** `GET /api/products/{id}` encuentra un producto por ID
- [x] **Actualizar:** `PUT /api/products/{id}` modifica un producto existente
- [x] **Eliminar:** `DELETE /api/products/{id}` borra un producto existente

### 🛡️ Validación de Datos
- [x] No se aceptan nombres vacíos
- [x] No se aceptan precios o stock negativos
- [x] No se aceptan categorías vacías
- [x] Se controla el ingreso de un ID no numérico

### ☕ Colecciones y POO
- [x] Los productos se persisten mediante JPA
- [x] Los atributos son privados, con getters y setters
- [x] La entidad `Product` tiene constructor

### ⚠️ Manejo de Excepciones
- [x] La API no se cae ante un dato incorrecto
- [x] Se usa un manejador global de excepciones
- [x] Al buscar, actualizar o eliminar un ID inexistente se devuelve `404` con un mensaje claro

### 🧪 Testing
- [x] Tests unitarios del servicio
- [x] Tests de los endpoints con MockMvc
- [x] Tests del repositorio con H2
- [x] Test de carga del contexto

### 📂 Organización
- [x] El código está separado en capas con responsabilidades claras
- [x] Los nombres de clases, métodos y variables son descriptivos (en inglés)
- [x] Los comentarios y mensajes de error están en español
- [x] El proyecto está documentado en `AGENTS.md`

## 🔌 Endpoints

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

## 🗂️ Estructura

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

## 🛠️ Tecnologías

- Java 17
- Spring Boot 4.2.0 (Web MVC + Data JPA)
- H2 en memoria
- JUnit 6, Mockito, AssertJ, MockMvc
- Maven Wrapper

La documentación detallada para desarrolladores y agentes está en [`AGENTS.md`](AGENTS.md).
