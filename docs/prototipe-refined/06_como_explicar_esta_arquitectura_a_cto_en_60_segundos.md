# Explicación Ejecutiva de la Arquitectura (para CTO)

La arquitectura de MetricsProcessor está diseñada para ser **modular, escalable y mantenible**, siguiendo principios de **DDD**, **Arquitectura Hexagonal** y **bounded contexts**.

En lugar de un monolito tradicional, el sistema se divide en módulos autónomos:

- `stations`: modela el dominio físico (estaciones, sensores, lecturas)
- `analytics`: agregación avanzada, correlaciones, health scoring
- `ingestion`: ingesta REST, Kafka y gRPC
- `metrics`: API pública de métricas agregadas
- `audit`: auditoría y trazabilidad
- `shared`: infraestructura común

Cada bounded context contiene su propio:
- dominio (entidades, agregados, servicios)
- casos de uso (application)
- adaptadores (infraestructura)
- API (REST o gRPC)
- tests (unit, integration, functional)

Esto permite:
- **evolución independiente** de cada módulo
- **onboarding rápido** para nuevos desarrolladores
- **testabilidad extrema** (cada módulo se prueba en aislamiento)
- **evitar dependencias cruzadas** (validado con ArchUnit)
- **preparación natural para microservicios** si se desea en el futuro

El dominio es puro Java, sin dependencias de Spring, lo que facilita testing y evita acoplamiento.

La ingesta soporta:
- REST para casos estándar
- gRPC para ingesta masiva (contract-first con protobuf)
- Kafka para eventos de dominio

La parte reactiva usa WebFlux para streaming en tiempo real de lecturas IoT.

La persistencia usa JPA con relaciones LAZY/EAGER bien definidas, evitando N+1 con EntityGraph y versionando la base de datos con Flyway.

En resumen: es una arquitectura moderna, modular y preparada para crecer sin comprometer la calidad ni la velocidad de desarrollo.
