# E-commerce REST API

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.4.4-6DB33F?logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-6-6DB33F?logo=springsecurity&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-ready-2496ED?logo=docker&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-blue)

API REST completa para gestión de e-commerce con autenticación JWT, control de acceso por roles (RBAC), catálogo de productos paginado, gestión de órdenes y documentación Swagger/OpenAPI.

## Qué demuestra este proyecto

| Concepto | Implementación |
|----------|---------------|
| JWT stateless | `JwtService` + `JwtAuthFilter` (Spring Security 6) |
| RBAC | `ADMIN` gestiona productos — `USER` crea y consulta sus órdenes |
| Arquitectura en capas | `Controller → Service → Repository → Entity` |
| Java 21 Records | DTOs inmutables como `ProductResponse`, `AuthResponse`, `OrderResponse` |
| Filtros dinámicos | JPQL con parámetros opcionales en `ProductRepository` |
| Bean Validation | Validaciones en records con mensajes descriptivos |
| GlobalExceptionHandler | Respuestas de error estructuradas para 400, 403, 404, 500 |
| Swagger/OpenAPI | Documentación interactiva con autenticación Bearer en `/swagger-ui.html` |
| Docker | `Dockerfile` multi-stage + `docker-compose.yml` con PostgreSQL |
| Integration tests | `ProductControllerTest` — MockMvc + H2, cubre RBAC y validaciones |

## Stack

- **Java 21** · **Spring Boot 3.4.4** · **Maven**
- **Spring Security 6** + **jjwt 0.12.6** — autenticación stateless
- **Spring Data JPA** · **PostgreSQL** (producción) · **H2** (tests)
- **Bean Validation** — validación en DTOs
- **Springdoc OpenAPI 2.6** — Swagger UI en `/swagger-ui.html`
- **Docker** — imagen multi-stage + compose con Postgres

## Endpoints

### Auth — público
| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/api/auth/register` | Registrar usuario → JWT |
| POST | `/api/auth/login` | Login → JWT |

### Products
| Método | Endpoint | Auth | Descripción |
|--------|----------|------|-------------|
| GET | `/api/products` | público | Catálogo paginado (filtros: `name`, `category`) |
| GET | `/api/products/{id}` | público | Obtener producto |
| POST | `/api/products` | ADMIN | Crear producto |
| PUT | `/api/products/{id}` | ADMIN | Actualizar producto |
| DELETE | `/api/products/{id}` | ADMIN | Eliminar producto |

### Orders
| Método | Endpoint | Auth | Descripción |
|--------|----------|------|-------------|
| POST | `/api/orders` | USER/ADMIN | Crear orden (descuenta stock) |
| GET | `/api/orders/my` | USER/ADMIN | Mis órdenes paginadas |
| GET | `/api/orders/{id}` | USER/ADMIN | Ver orden (propia o cualquiera si ADMIN) |

### Filtros disponibles en catálogo
```http
GET /api/products?name=laptop&category=Electronics&page=0&size=10&sort=price,asc
```

## Arquitectura

```
Controller → Service → Repository → Entity
                ↓
          GlobalExceptionHandler (400, 403, 404, 500)
```

### Flujo JWT
```
POST /api/auth/login
  → Spring Security autentica credenciales
  → JwtService genera token firmado (HS256, 24hs)
  → Cliente envía: Authorization: Bearer <token>
  → JwtAuthFilter valida token y setea SecurityContext
  → Spring Security aplica reglas de autorización por rol
```

### Respuesta de error estructurada
```json
// POST /api/products con precio inválido → 400 Bad Request
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "timestamp": "2024-11-15T14:30:00",
  "fieldErrors": {
    "price": "must be greater than 0.01",
    "name": "must not be blank"
  }
}
```

## Setup

### Opción A — Docker (recomendado)

```bash
docker-compose up --build
```

API disponible en `http://localhost:8080` · Swagger: `http://localhost:8080/swagger-ui.html`

### Opción B — Local con PostgreSQL

**Requisitos:** Java 21+, Maven 3.8+, PostgreSQL 14+

```sql
CREATE DATABASE ecommerce_db;
```

Editá `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/ecommerce_db
spring.datasource.username=postgres
spring.datasource.password=tu_password
app.jwt.secret=TU_SECRET_BASE64_DE_AL_MENOS_32_BYTES
```

```bash
mvn spring-boot:run
```

### Generar un JWT secret válido

```bash
openssl rand -base64 32
```

## Tests

```bash
mvn test
```

Tests corren con H2 en memoria — no requieren PostgreSQL.

| Clase | Tipo | Tests | Qué verifica |
|-------|------|-------|--------------|
| `ProductControllerTest` | Integration (MockMvc + H2) | 5 | CRUD, RBAC (ADMIN/USER/anon), validaciones |

## Estructura del proyecto

```
src/
├── main/java/com/axeldev/ecommerce/
│   ├── config/          # SecurityConfig, OpenApiConfig
│   ├── security/        # JwtService, JwtAuthFilter
│   ├── model/           # User, Product, Order, OrderItem + enums
│   ├── dto/             # Records: auth/, product/, order/
│   ├── repository/      # UserRepository, ProductRepository, OrderRepository
│   ├── service/         # AuthService, ProductService, OrderService
│   ├── controller/      # AuthController, ProductController, OrderController
│   └── exception/       # GlobalExceptionHandler, ResourceNotFoundException, ApiError
└── test/java/com/axeldev/ecommerce/
    └── controller/      # ProductControllerTest
```

## Licencia

MIT
