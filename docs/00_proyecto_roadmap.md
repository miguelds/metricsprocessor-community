# 📘 Roadmap del Proyecto: Metrics Processor (Java 21 + Spring Boot + Kafka)
### *Aprendizaje práctico e incremental basado en las preguntas de la entrevista técnica*

---

## 🧭 Visión General

El objetivo es construir un microservicio real llamado **metrics-processor**, que forma parte del ecosistema SenseStack.  
Este servicio:

- Consume eventos de sensores desde Kafka (`raw_readings`)
- Procesa, valida y transforma lecturas
- Publica métricas procesadas en otro topic (`processed_readings`)
- Expone endpoints para consultar métricas
- Implementa seguridad con OAuth2/JWT
- Usa persistencia, testing avanzado, CI/CD y patrones modernos

El proyecto se desarrollará **por iteraciones**, y cada iteración cubrirá **un bloque de la entrevista técnica**, aplicándolo en código real.

---

# 🧩 Iteración 0 — Setup del Proyecto

### Objetivos
- Crear proyecto Spring Boot 3.5.10 + Java 21
- Configurar Maven (`pom.xml`)
- Definir estructura de paquetes:
  net.migueldiez.sensestack.metricsprocessor

Código
- Crear `application.yml`
- Añadir dependencias:
- Spring Web
- Spring Kafka
- Spring Boot Actuator
- Lombok
- Testcontainers
- (Opcional) JPA + Flyway

---

# 🧩 Iteración 1 — Java Moderno + POO + Patrones (Bloque 1)

### Objetivos
- Usar **records** para modelar eventos (`RawReadingEvent`, `Payload`)
- Aplicar principios SOLID y POO
- Implementar **Strategy Pattern** para cálculos de métricas
- Implementar un **Singleton** (solo como ejercicio)
- Usar **Streams** para agrupar lecturas
- Diferenciar `Function` vs `Predicate`
- Usar características de Java 17/21:
- Pattern matching
- Switch expressions
- Virtual threads (opcional)

### Resultado
Un módulo de dominio limpio y moderno.

---

# 🧩 Iteración 2 — Spring Core (Bloque 2)

### Objetivos
- Crear beans con:
- `@Component`
- `@Service`
- `@Configuration`
- Inyección por constructor (recomendada)
- Usar `@Primary` y `@Qualifier` para estrategias
- Crear **profiles**: `dev`, `prod`, `test`
- Crear beans condicionales con `@ConditionalOnProperty`
- Entender y usar `ApplicationContext`

### Resultado
Un microservicio Spring bien estructurado y configurable.

---

# 🧩 Iteración 3 — Kafka (Bloque 3)

### Objetivos
- Configurar Kafka consumer y producer
- Crear:
- `@KafkaListener` para `raw_readings`
- `KafkaTemplate` para `processed_readings`
- Garantizar orden por partición (clave = `device_id`)
- Implementar:
- DLQ (Dead Letter Queue)
- Retry topics
- Idempotencia
- Reprocesar mensajes antiguos (reset offsets)
- Entender at-least-once vs exactly-once

### Resultado
Un pipeline Kafka → Procesamiento → Kafka totalmente funcional.

---

# 🧩 Iteración 4 — Seguridad / IAM (Bloque 4)

### Objetivos
- Diferenciar autenticación vs autorización
- Integrar OAuth2 con Spring Security
- Validar tokens JWT
- Configurar Keycloak:
- Realm
- Client
- Roles
- Implementar un interceptor de seguridad
- Implementar Client Credentials Flow

### Resultado
Endpoints protegidos y autenticación robusta.

---

# 🧩 Iteración 5 — REST vs gRPC (Bloque 5)

### Objetivos
- Crear API REST para consultar métricas
- Crear servicio gRPC para comunicación interna
- Evitar breaking changes en APIs
- Marcar campos como `deprecated` en Protobuf
- Entender ventajas de HTTP/2 en gRPC
- Implementar contract-first

### Resultado
Interfaces de comunicación modernas y versionadas.

---

# 🧩 Iteración 6 — Testing (Bloque 6)

### Objetivos
- Tests unitarios con JUnit + Mockito
- Tests de integración con Spring Boot Test
- Testcontainers:
- Kafka
- Postgres (si aplica)
- Mock de servicios externos con WireMock
- Aplicar pirámide de testing
- Configurar cobertura mínima con JaCoCo

### Resultado
Un servicio con test suite profesional.

---

# 🧩 Iteración 7 — Persistencia (Bloque 7)

### Objetivos
- Integrar JPA/Hibernate
- Diferenciar LAZY vs EAGER
- Mapear relaciones OneToMany
- Evitar N+1 queries
- Versionar base de datos con Flyway o Liquibase

### Resultado
Persistencia robusta y optimizada.

---

# 🧩 Iteración 8 — Git & CI/CD (Bloque 8)

### Objetivos
- Entender merge vs rebase
- Implementar GitFlow
- Resolver conflictos correctamente
- Crear Pull Requests bien formadas
- Crear pipeline CI/CD:
- Build
- Tests
- Lint
- Docker build
- Deploy

### Resultado
Un flujo de trabajo profesional y automatizado.

---

# 🧩 Iteración 9 — Programación Reactiva (Bloque 9)

### Objetivos
- Diferenciar programación imperativa vs reactiva
- Usar Mono y Flux
- Entender backpressure
- Comparar WebFlux vs MVC
- Comparar modelo reactivo vs virtual threads

### Resultado
Conocimiento avanzado de programación reactiva.

---

# 🧩 Resultado Final del Proyecto

Al finalizar todas las iteraciones tendrás:

- Un microservicio real, moderno y escalable
- Que implementa **todas** las preguntas de la entrevista
- Con código profesional y buenas prácticas
- Integrado con Kafka, OAuth2, JPA, Testcontainers, CI/CD
- Y que forma parte del ecosistema SenseStack

Este proyecto será tu **portfolio técnico** y tu **entrenamiento perfecto** para la entrevista.
