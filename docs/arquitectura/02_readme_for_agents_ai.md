# MetricsProcessor — Arquitectura y Onboarding

Bienvenido a **MetricsProcessor**, un backend modular diseñado siguiendo:

- Domain-Driven Design (DDD)
- Hexagonal Architecture (Ports & Adapters)
- Screaming Architecture
- Package-by-Component
- CQRS (cuando aplica)

El objetivo es que el proyecto **grite su dominio**, sea fácil de extender y permita que tanto desarrolladores como agentes de IA puedan navegarlo sin fricción.

---

## 🧱 Estructura de alto nivel

El proyecto está dividido en **bounded contexts**, cada uno autónomo:

metrics/     → lógica de métricas
audit/       → auditoría y trazabilidad
ingestion/   → ingestión Kafka
alerts/      → reglas y notificaciones
shared/      → infraestructura común

Código

Cada bounded context contiene:

api/            → controladores REST
application/    → casos de uso
domain/         → entidades, agregados, servicios de dominio
infrastructure/ → adaptadores (DB, Kafka, HTTP…)
config/         → configuración específica

Código

---

## 🚀 Cómo arrancar el proyecto

1. Instala Java 21
2. Instala Maven
3. Arranca PostgreSQL o usa Docker
4. Ejecuta:

mvn spring-boot:run

Código

Flyway aplicará las migraciones automáticamente.

---

## 🧪 Tests

- Tests unitarios en cada bounded context
- Tests de integración con MockMvc
- Tests de arquitectura con ArchUnit
- Tests de repositorio con H2

Ejecutar:

mvn test

Código

---

## 🧭 Cómo navegar el código

### Si buscas lógica de métricas:
metrics/domain/
metrics/application/
metrics/api/

Código

### Si buscas auditoría:
audit/domain/
audit/application/
audit/api/

Código

### Si buscas ingestión Kafka:
ingestion/infrastructure/kafka/

Código

### Si buscas seguridad:
shared/security/

Código

---

## 🧩 Cómo crear un nuevo bounded context

1. Copia la plantilla de `templates/bounded-context/`
2. Renómbralo
3. Implementa dominio → aplicación → infraestructura
4. Añade tests
5. Añade migraciones Flyway si necesitas tablas nuevas

---

## 🤖 Notas para agentes de IA

- Cada bounded context es autónomo
- No mezclar lógica entre contextos
- Usar `shared/` solo para infraestructura común
- Mantener las dependencias unidireccionales:  
  `domain → application → infrastructure → api`

---

## 📚 Documentación adicional

- C4 Model (nivel 1 y 2)
- Diagramas de flujo de ingestión
- Esquema de auditoría  