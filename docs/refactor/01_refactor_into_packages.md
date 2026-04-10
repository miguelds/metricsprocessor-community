✅ 1. LISTA COMPLETA DE MOVIMIENTOS DE ARCHIVOS
(origen → destino)
A continuación tienes todos los archivos del proyecto reubicados en la nueva arquitectura:

🟦 Bounded Context: audit
Dominio
Código
src/main/java/.../audit/AuditLog.java
→ src/main/java/.../audit/domain/AuditLog.java
Repositorio (puerto)
Código
src/main/java/.../audit/AuditLogRepository.java
→ src/main/java/.../audit/domain/AuditLogRepository.java
Especificaciones
Código
src/main/java/.../audit/AuditLogSpecs.java
→ src/main/java/.../audit/domain/AuditLogSpecs.java
Aplicación (casos de uso)
Código
src/main/java/.../audit/AuditLogService.java
→ src/main/java/.../audit/application/AuditLogService.java
API
Código
src/main/java/.../api/AuditAdminController.java
→ src/main/java/.../audit/api/AuditAdminController.java
DTO
Código
src/main/java/.../api/response/AuditLogResponse.java
→ src/main/java/.../audit/api/dto/AuditLogResponse.java
Infraestructura
Código
src/main/java/.../config/AuditFilter.java
→ src/main/java/.../audit/infrastructure/web/AuditFilter.java
🟩 Bounded Context: metrics
API
Código
src/main/java/.../api/MetricController.java
→ src/main/java/.../metrics/api/MetricController.java
DTOs
Código
src/main/java/.../api/dto/*.java
→ src/main/java/.../metrics/api/dto/*.java
Errores
Código
src/main/java/.../api/error/*.java
→ src/main/java/.../shared/api/error/*.java
Aplicación
Código
src/main/java/.../application/service/MetricService.java
→ src/main/java/.../metrics/application/MetricService.java

src/main/java/.../application/service/MetricMaxService.java
→ src/main/java/.../metrics/application/MetricMaxService.java
Dominio
Código
src/main/java/.../domain/service/MetricProcessor.java
→ src/main/java/.../metrics/domain/service/MetricProcessor.java

src/main/java/.../domain/strategy/*.java
→ src/main/java/.../metrics/domain/strategy/*.java

src/main/java/.../domain/singleton/MetricsConfigSingleton.java
→ src/main/java/.../metrics/domain/config/MetricsConfigSingleton.java
Eventos
Código
src/main/java/.../domain/event/*.java
→ src/main/java/.../metrics/domain/event/*.java
Kafka (infraestructura)
Código
src/main/java/.../kafka/consumer/MetricConsumer.java
→ src/main/java/.../ingestion/infrastructure/kafka/MetricConsumer.java

src/main/java/.../kafka/producer/MetricProducer.java
→ src/main/java/.../metrics/infrastructure/kafka/MetricProducer.java

src/main/java/.../kafka/dto/MetricEvent.java
→ src/main/java/.../metrics/domain/event/MetricEvent.java
🟧 Bounded Context: ingestion
Kafka Consumer
Código
src/main/java/.../kafka/consumer/MetricConsumer.java
→ src/main/java/.../ingestion/infrastructure/kafka/MetricConsumer.java
🟨 Shared (común)
Errores
Código
src/main/java/.../api/error/*.java
→ src/main/java/.../shared/api/error/*.java
Seguridad
Código
src/main/java/.../config/security/*.java (si existiera)
→ src/main/java/.../shared/security/*.java
Configuración
Código
src/main/java/.../config/*.java
→ src/main/java/.../shared/config/*.java
🟥 Aplicación principal
Código
src/main/java/.../MetricsprocessorApplication.java
→ src/main/java/.../shared/config/MetricsprocessorApplication.java
🧪 2. MOVIMIENTOS DE TESTS
Los tests deben reflejar la misma estructura.

Tests de audit
Código
src/test/java/.../audit/*.java
→ src/test/java/.../audit/* (igual estructura interna)
Tests de metrics
Código
src/test/java/.../api/MetricControllerTest.java
→ src/test/java/.../metrics/api/MetricControllerTest.java

src/test/java/.../application/service/MetricServiceSpringTest.java
→ src/test/java/.../metrics/application/MetricServiceSpringTest.java

src/test/java/.../domain/**/*.java
→ src/test/java/.../metrics/domain/**/*.java
Tests de ingestion
Código
src/test/java/.../kafka/**/*.java
→ src/test/java/.../ingestion/infrastructure/kafka/**/*.java
Tests de shared
Código
src/test/java/.../api/error/*.java
→ src/test/java/.../shared/api/error/*.java
Tests de arquitectura
Código
src/test/java/.../architecture/ArchitectureTest.java
→ src/test/java/.../architecture/ArchitectureTest.java (igual)
🧭 3. PLAN DE EJECUCIÓN PARA EL ASISTENTE DE CÓDIGO
Este es el plan paso a paso, en orden seguro para no romper tests:

PASO 1 — Crear la nueva estructura de carpetas
Crear:

Código
audit/{api,application,domain,infrastructure,config}
metrics/{api,application,domain,infrastructure,config}
ingestion/{api,application,domain,infrastructure,config}
shared/{api,domain,infrastructure,security,config}
PASO 2 — Mover archivos siguiendo la lista anterior
Mover uno a uno los archivos a su nueva ubicación.

PASO 3 — Actualizar los package de cada archivo
Ejemplo:

Código
package net.migueldiez.sensestack.metricsprocessor.audit;
→
package net.migueldiez.sensestack.metricsprocessor.audit.domain;
PASO 4 — Actualizar imports rotos
El asistente debe:

corregir imports automáticamente

eliminar imports no usados

evitar dependencias cruzadas entre bounded contexts

PASO 5 — Ajustar referencias internas
Ejemplos:

AuditLogRepository ahora está en audit.domain

MetricEvent ahora está en metrics.domain.event

MetricConsumer ahora está en ingestion.infrastructure.kafka

PASO 6 — Ejecutar tests y corregir fallos
El asistente debe:

ejecutar todos los tests

corregir rutas rotas

corregir imports

corregir dependencias

PASO 7 — Ejecutar ArchUnit
Para validar:

domain no depende de infrastructure

bounded contexts no dependen entre sí

PASO 8 — Commit final
Con mensaje:

Código
refactor: reorganize project into bounded contexts (DDD + Hexagonal)