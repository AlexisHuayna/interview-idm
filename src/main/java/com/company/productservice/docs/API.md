# Product Service API Documentation

## Overview

Reactive REST API for product management built with Spring WebFlux and R2DBC.

## Base URL

```
/api/v1/products
```

## Endpoints

| Method | Path | Description | Status |
|--------|------|-------------|--------|
| POST | `/api/v1/products` | Create product | 201 |
| GET | `/api/v1/products` | List products (paginated) | 200 |
| GET | `/api/v1/products/{id}` | Get product by ID | 200 |
| PUT | `/api/v1/products/{id}` | Update product | 200 |
| DELETE | `/api/v1/products/{id}` | Delete product | 204 |

## Swagger UI

Interactive documentation available at:

```
http://localhost:8080/swagger-ui.html
```

## Error Format

```json
{
  "timestamp": "2026-06-19T12:00:00",
  "status": 404,
  "error": "Product not found",
  "message": "Product with id 10 does not exist",
  "path": "/api/v1/products/10"
}
```
