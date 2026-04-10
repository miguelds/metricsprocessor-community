# 🧱 Diagrama C4 — Nivel 2 (Contenedores)

## Contenedores principales

1. **API HTTP (Spring MVC + WebFlux)**
    - Expone:
        - `/api/metrics/...`
        - `/api/stations/...`
    - Tecnologías: Spring Boot, MVC, WebFlux

2. **gRPC Server**
    - Servicio: `ReadingIngestionService`
    - Uso: ingesta masiva de lecturas

3. **Aplicación de Dominio (Spring Boot Core)**
    - Contiene bounded contexts:
        - `stations`
        - `analytics`
        - `ingestion`
        - `metrics`
        - `audit`
    - Ejecuta casos de uso, orquestación, lógica de dominio.

4. **Base de datos PostgreSQL**
    - Tablas:
        - `stations`
        - `station_sensors`
        - `sensor_readings`
        - `audit_log`
    - Versionado con Flyway.

5. **Kafka**
    - Topics:
        - `ReadingIngested`
        - `StationAggregated`
        - (otros futuros)

---

## Relaciones entre contenedores

- API HTTP → Aplicación de Dominio
- gRPC Server → Aplicación de Dominio
- Aplicación de Dominio → PostgreSQL
- Aplicación de Dominio → Kafka
- Aplicación de Dominio → Keycloak (validación JWT, si aplica)

---

## Mapeo de bounded contexts a contenedores

- `stations` → vive en la Aplicación de Dominio (modela estaciones y lecturas).
- `analytics` → vive en la Aplicación de Dominio (agregación, correlaciones, health).
- `ingestion` → expuesto vía gRPC + REST, orquesta ingesta hacia `stations`/`analytics`.
- `metrics` → expuesto vía REST, consulta `analytics`/`stations`.
- `audit` → interceptores/filters + persistencia en PostgreSQL.

