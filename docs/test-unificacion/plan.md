### Plan de Unificación de Tests — metricsprocessor

**Fecha**: 2026-02-22  
**Estado**: ✅ Completado  
**Objetivo**: Unificar la ejecución de tests para que `./mvnw clean test` produzca el mismo resultado predecible en los tres entornos: IDE local, Docker y OpenHands sandbox.

---

#### Diagnóstico inicial

| # | Severidad | Inconsistencia | Impacto |
|---|---|---|---|
| 1 | 🔴 Crítica | 3 tests `*IT.java` nunca se ejecutaban (surefire solo incluía `*Test.java`/`*Tests.java`, no había failsafe) | Código de integración sin validar |
| 2 | 🔴 Crítica | OpenHands `.env` sobrescribía `SPRING_PROFILES_ACTIVE=openhands`, eliminando el perfil `test` | Tests fallaban o se comportaban diferente |
| 3 | 🟡 Alta | Local usaba H2 (`create-drop`, Flyway off) vs Docker usaba PostgreSQL (Flyway on) | Falsos positivos, migraciones no validadas |
| 4 | 🟡 Alta | `TestcontainersConfiguration` existía pero estaba completamente comentada | Solución disponible sin activar |
| 5 | 🟡 Alta | Schema desalineado: `sensor_readings.value` en Flyway vs `reading_value` en JPA; tabla `sensor_catalog` ausente de migraciones | Tests con PostgreSQL real fallaban |
| 6 | 🟡 Media | `application-test.yml` apuntaba Kafka a `localhost:9092` sin servicio real | Riesgo de fallos silenciosos |
| 7 | 🟢 Baja | Redundancias: env vars duplicadas, `SPRING_PROFILES_INCLUDE` + `SPRING_PROFILES_ACTIVE` | Confusión y mantenimiento innecesario |

---

### Cambios realizados

#### Fase 1: Testcontainers como backend unificado (local + Docker)

**Archivos modificados:**
- `src/test/java/.../TestcontainersConfiguration.java` — Descomentados y activados beans de `PostgreSQLContainer` (postgres:14.1) y `KafkaContainer` (confluentinc/cp-kafka:7.6.1) con `@ServiceConnection`. Añadido `@Profile("!test-openhands")` para desactivarse en OpenHands.
- `src/test/resources/application-test.yml` — Cambiado de H2 a PostgreSQL: driver `org.postgresql.Driver`, dialecto `PostgreSQLDialect`, `ddl-auto: none`, Flyway habilitado con `locations: classpath:db/migration`
- **15 archivos de test** — Añadido `@Import(TestcontainersConfiguration.class)` en todos los `@SpringBootTest` y `@DataJpaTest`:
  - `MetricsprocessorApplicationTests`
  - `ConditionalConfigTest`
  - `IngestionControllerTest`
  - `ReadingIngestionFunctionalTest`
  - `ReadingIngestionGrpcServiceIT`
  - `ReadingProducerIT` (reescrito: migrado de `@EmbeddedKafka` a Testcontainers Kafka, usa `ProducerFactory` para obtener bootstrap-servers)
  - `MetricControllerTest`
  - `MetricsAggregationControllerTest`
  - `MetricsControllerSecurityTest`
  - `RealJwtValidationTest`
  - `MetricServiceSpringTest`
  - `SensorControllerTest`
  - `StationControllerTest`
  - `AuditLogRepositoryTest` (cambiado `Replace.ANY` → `Replace.NONE`)
  - `SensorReadingRepositoryJpaIT` (cambiado `Replace.ANY` → `Replace.NONE`)

#### Fase 2: Tests de integración incluidos

**Archivo modificado:**
- `pom.xml` — Añadido `<include>**/*IT.java</include>` en `maven-surefire-plugin`

**Tests ahora ejecutados que antes se ignoraban:**
- `ReadingProducerIT` — Test de publicación Kafka end-to-end
- `ReadingIngestionGrpcServiceIT` — Test de servicio gRPC
- `SensorReadingRepositoryJpaIT` — Test de persistencia JPA

#### Fase 3: Simplificación de perfiles

**Archivos modificados:**
- `src/main/resources/application.yml` — Eliminado grupo `test-docker`, restaurado `include: ${SPRING_PROFILES_INCLUDE:}` para soporte de OpenHands
- `Makefile` — Simplificado: `docker-test` usa `./mvnw clean test`, renombrado `local-test` → `test`
- `mvnw` — Restaurada carga de `.env` (si existe) para inyectar `SPRING_PROFILES_INCLUDE` en OpenHands sandbox

#### Fase 4: Fix de schema

**Archivo creado:**
- `src/main/resources/db/migration/V6__fix_schema_alignment.sql`:
  - `ALTER TABLE sensor_readings RENAME COLUMN value TO reading_value` (alinea con `@Column(name = "reading_value")`)
  - `CREATE TABLE sensor_catalog` (alinea con `@Table(name = "sensor_catalog")`)

#### Fase 5: Perfil test-openhands para sandbox sin Testcontainers

**Problema**: El sandbox de OpenHands no tiene acceso al daemon Docker del host, por lo que Testcontainers no puede crear contenedores efímeros. Error: `Previous attempts to find a Docker environment failed. Will not retry.`

**Solución**: Nuevo perfil `test-openhands` que conecta a servicios externos de docker-compose accesibles via `workstation.migueldiez.local`.

**Arquitectura:**
```
Host (docker-compose)
  ├── postgres-metrics-test (puerto 5233) ← sandbox conecta aquí
  ├── kafka-test (puerto 9093)            ← sandbox conecta aquí
  └── keycloak (puerto 8083)              ← sandbox conecta aquí

OpenHands sandbox
  └── ./mvnw clean test
        ├── Perfil: test (de application.properties)
        ├── Perfil: test-openhands (de SPRING_PROFILES_INCLUDE via .env)
        ├── TestcontainersConfiguration: DESACTIVADA (@Profile("!test-openhands"))
        └── Conexión: servicios externos de docker-compose
```

**Archivos creados/modificados:**

- `src/test/resources/application-test-openhands.yml` — Configuración de servicios externos:
  - `spring.datasource.url: jdbc:postgresql://workstation.migueldiez.local:5233/metricsdb`
  - `spring.kafka.bootstrap-servers: workstation.migueldiez.local:9093`
  - `keycloak.auth-server-url: http://workstation.migueldiez.local:8083`
  - Flyway con `clean-disabled: false` y `clean-on-validation-error: true`

- `src/test/java/.../TestcontainersConfiguration.java` — Añadido `@Profile("!test-openhands")` para que los beans de contenedores NO se creen cuando el perfil test-openhands está activo

- `src/test/java/.../FlywayCleanMigrateInitializer.java` — Nueva clase `@Configuration @Profile("test-openhands")` que ejecuta `flyway.clean()` + `flyway.migrate()` al inicio de cada ejecución de tests. Necesario porque la BD externa es persistente.

- `ai/sandbox/.env` — Solo contiene `SPRING_PROFILES_INCLUDE=test-openhands` (NO setea `SPRING_PROFILES_ACTIVE` para no interferir con el perfil `test`)

- `ai/sandbox/init.sh` — Simplificado: instala dependencias, clona repo, copia `ai/sandbox/.env` → `.env` en root del proyecto

- `ai/openhands/launch-docker.sh` — Restaurado a versión simple (solo lanza OpenHands, sin DinD)

- `docker-compose.yml` — Añadidos servicios `kafka-test` (puerto 9093) y `postgres-metrics-test` (puerto 5233) para tests desde el sandbox

**Configuración clave:**

| Variable | Valor | Dónde se setea | Propósito |
|---|---|---|---|
| `SPRING_PROFILES_INCLUDE` | `test-openhands` | `ai/sandbox/.env` → `.env` en root | Activa perfil de servicios externos |
| `spring.profiles.active` | `test` | `src/test/resources/application.properties` | Perfil base de tests (no se sobreescribe) |

**Flujo de activación en el sandbox:**
```
mvnw carga .env → SPRING_PROFILES_INCLUDE=test-openhands
  → application.yml include: ${SPRING_PROFILES_INCLUDE:} → activa test-openhands
  → application.properties → spring.profiles.active=test
  → Perfiles activos: test + test-openhands
  → application-test.yml + application-test-openhands.yml se cargan
  → TestcontainersConfiguration: @Profile("!test-openhands") → NO se carga
  → FlywayCleanMigrateInitializer: @Profile("test-openhands") → SÍ se carga
  → Conexión a servicios externos de docker-compose
```

---

### Resultado final

```
Tests run: 97, Failures: 0, Errors: 0, Skipped: 1
BUILD SUCCESS (43s)
```

| Entorno | Comando | Perfiles | Infraestructura |
|---|---|---|---|
| IDE local | `./mvnw clean test` | `test` | Testcontainers (PostgreSQL + Kafka efímeros) |
| Docker | `make docker-test` | `test` | Testcontainers (PostgreSQL + Kafka efímeros) |
| OpenHands sandbox | `./mvnw clean test` | `test` + `test-openhands` | Servicios externos (docker-compose del host) |

**Un solo comando (`./mvnw clean test`) → resultado predecible en los tres entornos.**

---

### Prerequisitos por entorno

| Entorno | Requisitos |
|---|---|
| **IDE local** | Docker disponible (para Testcontainers) |
| **Docker** | Docker socket montado en contenedor (automático via docker-compose), imagen con Docker CLI instalado |
| **OpenHands sandbox** | Servicios `kafka-test`, `postgres-metrics-test` y `keycloak` levantados en docker-compose del host. `.env` en root del proyecto (copiado por `init.sh`). |

### Archivos eliminados/obsoletos

- `src/test/resources/application-test-docker.yml` — Ya no existe
- `.env` en root del proyecto — Solo debe existir en el sandbox (copiado por `init.sh`). En desarrollo local NO debe estar presente. Template disponible en `.env.openhands`.
