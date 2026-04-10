# SenseStack MetricsProcessor — Arquitectura Modular DDD + Hexagonal

Bienvenido a **MetricsProcessor**, un backend modular diseñado para procesar, agregar y analizar métricas IoT provenientes de estaciones ESP32.  
El sistema está construido siguiendo:

- Domain‑Driven Design (DDD)
- Arquitectura Hexagonal (Ports & Adapters)
- Bounded Contexts
- Spring Boot 3 + Java 21
- Kafka (event‑driven)
- REST + gRPC
- WebFlux reactivo
- Flyway para versionado de base de datos

---

## 🧱 Arquitectura General

El proyecto está dividido en **bounded contexts**, cada uno autónomo:

stations/     → dominio físico (estaciones, sensores, lecturas)
analytics/    → agregación, correlaciones, health scoring
ingestion/    → ingesta REST + gRPC + Kafka
metrics/      → API pública de métricas agregadas
audit/        → auditoría y trazabilidad
shared/       → infraestructura común (errores, seguridad, config)

Código

Cada bounded context contiene:

api/            → controladores REST o gRPC
application/    → casos de uso
domain/         → entidades, agregados, servicios de dominio
infrastructure/ → adaptadores (JPA, Kafka, gRPC…)
test/           → unit, integration, functional

Código

---

## 🚀 Arranque del Proyecto

1. Java 21
2. Maven 3.9+
3. PostgreSQL
4. Kafka (opcional para eventos)

Ejecutar:

mvn spring-boot:run

Código

Flyway aplicará las migraciones automáticamente.

---

## 🧪 Testing

Cada bounded context contiene:

test/unit
test/integration
test/functional

Código

Tecnologías:

- JUnit 5
- Testcontainers
- MockMvc
- gRPC test harness
- ArchUnit

Ejecutar:

mvn test

Código

---

## 🧭 Navegación rápida

### Métricas agregadas (REST)
GET /api/metrics/stations/{id}/aggregate
GET /api/metrics/stations/{id}/aggregate/metrics
GET /api/metrics/stations/{id}/aggregate/correlations

Código

### Ingesta masiva (gRPC)
rpc IngestBatch(IngestBatchRequest) returns (IngestBatchResponse)

Código

### Streaming reactivo (WebFlux)
GET /api/stations/{id}/stream-readings

Código

---

## 🧩 Bounded Contexts

### `stations/`
Modela el dominio físico: estaciones, sensores, lecturas, correlaciones, health score.

### `analytics/`
Agregación avanzada, correlaciones, health scoring, publicación de eventos.

### `ingestion/`
Ingesta REST, gRPC y Kafka.

### `metrics/`
API pública de métricas agregadas.

### `audit/`
Auditoría y trazabilidad.

---

## 📚 Documentación adicional

- ADRs en `/docs/adr/`
- Diagramas C4 en `/docs/architecture/`