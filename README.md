# Product Service

Microservicio reactivo de **Gestión de Productos** construido con Spring WebFlux, Spring Data R2DBC y Clean Architecture. Diseñado como solución de nivel **Semi Senior / Senior Backend Java** para pruebas técnicas y demostración de buenas prácticas en entornos de producción.

---

## 1. Arquitectura

El proyecto sigue **Clean Architecture** con separación clara de responsabilidades e inversión de dependencias:

```
┌─────────────────────────────────────────────────────────┐
│                    Controller Layer                      │
│              (ProductController - WebFlux)               │
└──────────────────────────┬──────────────────────────────┘
                           │
┌──────────────────────────▼──────────────────────────────┐
│                     Service Layer                        │
│         ProductService (interface) / ProductServiceImpl    │
└──────────────────────────┬──────────────────────────────┘
                           │
┌──────────────────────────▼──────────────────────────────┐
│                   Repository Layer                       │
│              ProductRepository (R2DBC)                   │
└──────────────────────────┬──────────────────────────────┘
                           │
┌──────────────────────────▼──────────────────────────────┐
│                   Database (H2 R2DBC)                    │
└─────────────────────────────────────────────────────────┘
```

**Principios aplicados:**
- Single Responsibility (SRP)
- Open/Closed (OCP)
- Liskov Substitution (LSP)
- Interface Segregation (ISP)
- Dependency Inversion (DIP)
- Constructor Injection (sin `@Autowired` en campos)
- Programación reactiva end-to-end (`Mono` / `Flux`)
- Programación funcional (lambdas, method references, `Predicate`, `Function`)

---

## 2. Stack tecnológico

| Categoría | Tecnología |
|-----------|------------|
| Lenguaje | Java 17 |
| Framework | Spring Boot 3.3.x |
| Web | Spring WebFlux |
| Persistencia | Spring Data R2DBC |
| Base de datos | H2 (R2DBC Driver) |
| Mapping | MapStruct |
| Validación | Jakarta Validation API |
| Documentación | springdoc-openapi (Swagger UI) |
| Observabilidad | Spring Actuator, SLF4J + Logback |
| Testing | JUnit 5, Mockito, Reactor Test, WebTestClient, Testcontainers |
| Cobertura | JaCoCo (≥ 80% en Service) |
| Contenedores | Docker, Docker Compose |
| CI/CD | GitHub Actions |

---

## 3. Cómo ejecutar localmente

### Prerrequisitos
- Java 17+
- Maven 3.9+
- (Opcional) Docker y Docker Compose

### Ejecución con Maven

```bash
# Compilar, testear y empaquetar
./mvnw clean install

# Ejecutar la aplicación
./mvnw spring-boot:run
```

> El proyecto incluye **Maven Wrapper** (`./mvnw`). También puedes usar `mvn` si lo tienes instalado globalmente.

La aplicación inicia en `http://localhost:8080` con el profile `dev` por defecto.

### Variables de entorno (opcional)

| Variable | Descripción | Default |
|----------|-------------|---------|
| `SPRING_PROFILES_ACTIVE` | Profile activo | `dev` |
| `SERVER_PORT` | Puerto HTTP | `8080` |
| `R2DBC_URL` | URL de conexión R2DBC | H2 in-memory |
| `R2DBC_USERNAME` | Usuario DB | `sa` |
| `R2DBC_PASSWORD` | Password DB | *(vacío)* |

---

## 4. Docker

### Build y ejecución

```bash
# Construir imagen y levantar servicios
docker compose up --build

# En segundo plano
docker compose up --build -d

# Detener servicios
docker compose down
```

El **Dockerfile** usa **multi-stage build**:
1. **Stage 1:** `maven:3.9-eclipse-temurin-17` — compila el JAR
2. **Stage 2:** `eclipse-temurin:17-jre` — imagen mínima de runtime con `curl` para health checks

**Health check:** `GET /actuator/health` cada 10 segundos.

---

## 5. Endpoints

Base URL: `/api/v1/products`

| Método | Endpoint | Descripción | HTTP Status |
|--------|----------|-------------|-------------|
| `POST` | `/api/v1/products` | Crear producto | 201 |
| `GET` | `/api/v1/products` | Listar productos (paginado) | 200 |
| `GET` | `/api/v1/products/{id}` | Obtener producto por ID | 200 |
| `PUT` | `/api/v1/products/{id}` | Actualizar producto | 200 |
| `DELETE` | `/api/v1/products/{id}` | Eliminar producto | 204 |

### Paginación

```
GET /api/v1/products?page=0&size=10
```

**Respuesta:**
```json
{
  "content": [
    {
      "id": 1,
      "name": "Wireless Mouse",
      "description": "Ergonomic wireless mouse with USB receiver",
      "price": 29.99,
      "stock": 150,
      "createdAt": "2026-06-19T12:00:00"
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 6
}
```

Implementada con operadores reactivos: `skip()`, `take()`, `collectList()`, `zipWith()`.

### Actuator

| Endpoint | Descripción |
|----------|-------------|
| `/actuator/health` | Health check |
| `/actuator/info` | Información de la app |
| `/actuator/metrics` | Métricas JVM/HTTP |

---

## 6. Swagger

Documentación interactiva disponible en:

```
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Incluye documentación de requests, responses, códigos de error y ejemplos.

---

## 7. Ejemplos cURL

### Crear producto
```bash
curl -X POST http://localhost:8080/api/v1/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Gaming Monitor",
    "description": "27 inch 144Hz gaming monitor",
    "price": 349.99,
    "stock": 30
  }'
```

### Listar productos (paginado)
```bash
curl "http://localhost:8080/api/v1/products?page=0&size=5"
```

### Obtener producto por ID
```bash
curl http://localhost:8080/api/v1/products/1
```

### Actualizar producto
```bash
curl -X PUT http://localhost:8080/api/v1/products/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Wireless Mouse Pro",
    "description": "Updated ergonomic mouse",
    "price": 34.99,
    "stock": 120
  }'
```

### Eliminar producto
```bash
curl -X DELETE http://localhost:8080/api/v1/products/1
```

### Health check
```bash
curl http://localhost:8080/actuator/health
```

---

## 8. Cómo correr tests

```bash
# Todos los tests
./mvnw test

# Test de un paquete específico
./mvnw test -Dtest=ProductServiceImplTest

# Tests de integración + unitarios con verify
./mvnw verify
```

**Tipos de tests incluidos:**
- **Unitarios:** `ProductServiceImplTest` (Mockito + StepVerifier)
- **WebFlux:** `ProductControllerTest` (`@WebFluxTest` + WebTestClient)
- **Integración:** `ProductIntegrationTest` (`@SpringBootTest` + H2)
- **Testcontainers:** `ProductServiceTestcontainersTest` (PostgreSQL, se omite si Docker no está disponible)

---

## 9. Cómo generar cobertura

```bash
./mvnw verify
```

El reporte JaCoCo se genera en:

```
target/site/jacoco/index.html
```

**Umbral configurado:** el build falla si la cobertura de líneas en `service.impl.*` es menor al **80%**.

---

## 10. Estructura de carpetas

```
com.company.productservice/
├── config/              # R2DBC, OpenAPI
├── controller/          # REST controllers (WebFlux)
├── dto/
│   ├── request/         # CreateProductRequest, UpdateProductRequest
│   └── response/        # ProductResponse, PagedProductResponse, ErrorResponse
├── exception/           # Excepciones de dominio
├── handler/             # GlobalExceptionHandler (@RestControllerAdvice)
├── mapper/              # MapStruct mappers
├── model/               # Entidad Product
├── repository/          # ReactiveCrudRepository
├── service/
│   ├── ProductService.java
│   └── impl/
│       └── ProductServiceImpl.java
├── util/                # PaginationValidator
├── docs/                # Documentación API
└── ProductServiceApplication.java
```

---

## 11. Decisiones técnicas

| Decisión | Justificación |
|----------|---------------|
| **WebFlux + R2DBC** | Stack 100% reactivo, non-blocking I/O de extremo a extremo |
| **Java Records para DTOs** | Inmutabilidad, menos boilerplate, alineado con programación funcional |
| **MapStruct** | Mapping type-safe en compile-time, sin reflexión en runtime |
| **Paginación manual (`skip`/`take`)** | Cumple requisito explícito de la prueba; control total del flujo reactivo |
| **H2 in-memory** | Zero-config para desarrollo y demos; fácil de dockerizar |
| **Testcontainers con PostgreSQL** | H2 R2DBC no tiene módulo Testcontainers oficial; PostgreSQL valida compatibilidad R2DBC real |
| **Constructor Injection** | Testeable, inmutable, explícita; evita field injection |
| **Profiles dev/prod** | Configuración externalizada; prod exige variables de entorno para DB |
| **JaCoCo en verify** | Quality gate automatizado en CI |
| **GlobalExceptionHandler reactivo** | Respuestas de error consistentes (`ErrorResponse`) en toda la API |

---

## 12. Posibles mejoras futuras

- Migrar a **PostgreSQL** o **MySQL** en producción (driver R2DBC ya preparado)
- Agregar **Redis** para cache reactivo de productos frecuentes
- Implementar **event sourcing** con Kafka/RabbitMQ para auditoría de cambios
- Agregar **rate limiting** con Spring Cloud Gateway o Bucket4j
- Implementar **OAuth2 / JWT** para autenticación y autorización
- Agregar **métricas custom** (Micrometer) y tracing distribuido (OpenTelemetry)
- Implementar **soft delete** y versionado optimista
- Agregar **contract tests** (Spring Cloud Contract / Pact)
- Despliegue en **Kubernetes** con Helm charts y HPA
- Implementar **CQRS** para separar lecturas y escrituras en alta escala

---

## Licencia

Apache 2.0
