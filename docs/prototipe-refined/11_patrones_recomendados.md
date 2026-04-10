# ✅ Patrones recomendados en MetricsProcessor

Este documento recoge los **patrones que SÍ queremos ver** en el código del proyecto.

---

## 🧱 1. Patrones de Arquitectura

### ✅ 1.1. Bounded Contexts claros
- Cada módulo (`stations`, `analytics`, `ingestion`, `metrics`, `audit`, `shared`) tiene:
    - `api/`
    - `application/`
    - `domain/`
    - `infrastructure/`
    - `test/`

### ✅ 1.2. Arquitectura Hexagonal (Ports & Adapters)
- `domain` define contratos y modelos.
- `application` coordina casos de uso.
- `infrastructure` implementa adaptadores (JPA, Kafka, gRPC, REST).

### ✅ 1.3. Package-by-Component
- Agrupar por **módulo funcional**, no por capas técnicas globales.

---

## 🧩 2. Patrones de Dominio (DDD)

### ✅ 2.1. Entidades ricas
- Contienen comportamiento, no solo datos.
- Mantienen invariantes.

### ✅ 2.2. Value Objects
- Inmutables.
- Con validación en el constructor.
- Representan conceptos del dominio (ej: `StationHealthScore`, `AggregateMetrics`).

### ✅ 2.3. Servicios de dominio puros
- Sin dependencias de Spring.
- Solo lógica de negocio.

### ✅ 2.4. Lenguaje ubicuo
- Nombres de clases, métodos y paquetes alineados con el dominio (ej: `StationAggregateSnapshot`, `ReadingIngested`).

---

## 🚀 3. Patrones en Application Layer

### ✅ 3.1. Command Pattern
- Casos de uso reciben `Command` (`record`) con datos de entrada.
- Ej: `IngestReadingCommand`, `RunAggregationCommand`.

### ✅ 3.2. Orquestadores
- Clases como `AggregationOrchestrator` coordinan:
    - repositorios,
    - servicios de dominio,
    - publicación de eventos.

### ✅ 3.3. Transacciones explícitas
- `@Transactional` en métodos de casos de uso, no en el dominio.

---

## 🗄️ 4. Patrones de Persistencia

### ✅ 4.1. Repositorios de dominio
- Interfaces en `domain.repository`.
- Implementaciones en `infrastructure.persistence`.

### ✅ 4.2. Adaptadores JPA
- Entidades JPA en `infrastructure`.
- Mapeo a modelos de dominio en repositorios.

### ✅ 4.3. Flyway para versionado
- Una migración por cambio.
- Nunca modificar migraciones ya aplicadas.

---

## 🌐 5. Patrones de API (REST/gRPC)

### ✅ 5.1. DTOs específicos
- No exponer entidades JPA.
- DTOs por bounded context si es necesario.

### ✅ 5.2. Contract-first en gRPC
- Definir `.proto` primero.
- Generar código a partir del contrato.

### ✅ 5.3. Versionado de API
- Versionar endpoints o contratos cuando haya breaking changes.

---

## 🔐 6. Patrones de Seguridad

### ✅ 6.1. Delegar en Spring Security
- Validación de JWT centralizada.
- Configuración declarativa.

---

## 🧪 7. Patrones de Testing

### ✅ 7.1. Pirámide de testing
- Muchos tests unitarios.
- Menos de integración.
- Pocos funcionales end-to-end.

### ✅ 7.2. Testcontainers
- Para PostgreSQL, Kafka, etc.

### ✅ 7.3. ArchUnit
- Para validar dependencias entre bounded contexts.

---

## ⚙️ 8. Patrones de Calidad

### ✅ 8.1. ADRs
- Documentar decisiones arquitectónicas relevantes.

### ✅ 8.2. Code Review con checklist
- Usar el checklist de PRs del proyecto.

