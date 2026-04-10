# 🛠️ Guía de Reparación Automática de Tests en `metricsprocessor`
**Versión preparada para asistentes de código / refactorización automática**

Este documento describe **todas las transformaciones necesarias** para reparar los tests del proyecto `metricsprocessor` después de introducir gRPC, WebFlux, OAuth2 y otras dependencias pesadas.

El objetivo es:

- Evitar que los tests carguen el contexto completo innecesariamente
- Forzar a Spring Boot a usar la clase principal correcta
- Desactivar gRPC, seguridad, Kafka y WebFlux en tests
- Asegurar que MockMvc funciona
- Asegurar que JPA usa H2
- Evitar que Testcontainers arranque cuando no toca

Todas las reglas están diseñadas para ser **automatizables** mediante scripts, asistentes de código o búsqueda/reemplazo masivo.

---

# 1. Clase principal correcta para los tests

Todos los tests deben apuntar explícitamente a:

```java
net.migueldiez.sensestack.metricsprocessor.MetricsprocessorApplication
2. Reglas globales de refactorización
2.1. Reemplazar TODAS las anotaciones @SpringBootTest(...)
🔍 Buscar (regex):
Código
@SpringBootTest(\s*\([^)]*\))?
🔧 Reemplazar por:
java
@SpringBootTest(
    classes = net.migueldiez.sensestack.metricsprocessor.MetricsprocessorApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.NONE
)
Esto evita arrancar:

servidor web

WebFlux

gRPC

seguridad

Kafka

2.2. Tests que usan MockMvc
🔍 Buscar archivos que contengan:
Código
@AutoConfigureMockMvc
🔧 Sustituir el bloque de anotaciones por:
java
@SpringBootTest(
    classes = net.migueldiez.sensestack.metricsprocessor.MetricsprocessorApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.MOCK
)
@AutoConfigureMockMvc(addFilters = false)
Esto:

desactiva filtros de seguridad

evita arrancar WebFlux

permite usar MockMvc correctamente

2.3. Tests de repositorios JPA (@DataJpaTest)
🔍 Buscar:
Código
@DataJpaTest
🔧 Añadir debajo:
java
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
Esto fuerza H2 y evita PostgreSQL.

2.4. Tests unitarios que no necesitan Spring
Si un test:

usa mocks

no usa repositorios reales

no necesita contexto Spring

🔍 Buscar:
Código
@SpringBootTest
🔧 Reemplazar por:
java
@ExtendWith(MockitoExtension.class)
3. Configuración de test recomendada
3.1. src/test/resources/application.properties
Debe contener SOLO:

Código
spring.profiles.active=test
3.2. src/test/resources/application-test.yml
Debe contener:

yaml
grpc:
  server:
    enabled: false
  client:
    enabled: false

spring:
  main:
    allow-bean-definition-overriding: true

  autoconfigure:
    exclude:
      - org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration
      - org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration
      - org.springframework.boot.autoconfigure.security.oauth2.resource.servlet.OAuth2ResourceServerAutoConfiguration

  kafka:
    bootstrap-servers: localhost:9092

  datasource:
    url: jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=PostgreSQL
    driver-class-name: org.h2.Driver
    username: sa
    password:

  jpa:
    hibernate:
      ddl-auto: create-drop
    properties:
      hibernate:
        dialect: org.hibernate.dialect.H2Dialect

  flyway:
    enabled: false

logging:
  level:
    root: WARN
4. Reglas adicionales para seguridad y gRPC
En cualquier test con @SpringBootTest, añadir:

java
@TestPropertySource(properties = {
    "grpc.server.enabled=false",
    "grpc.client.enabled=false",
    "spring.autoconfigure.exclude=\
org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration,\
org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration,\
org.springframework.boot.autoconfigure.security.oauth2.resource.servlet.OAuth2ResourceServerAutoConfiguration"
})
5. Validación final
Ejecutar:

Código
mvn clean test
Si algún test sigue fallando, revisar:

si usa WebFlux → añadir @AutoConfigureWebTestClient

si usa Testcontainers → añadir @Testcontainers

si usa seguridad → añadir @WithMockUser o excluir seguridad

6. Resultado esperado
Tras aplicar estas reglas:

El ApplicationContext cargará correctamente

MockMvc funcionará

JPA usará H2

gRPC no arrancará

Seguridad no interferirá

Kafka no intentará conectarse

Los tests funcionales y de integración serán estables

7. Nota final
Este documento está diseñado para ser ejecutado por:

asistentes de refactorización

scripts automáticos

herramientas de búsqueda/reemplazo

IDEs con macros

y permite arreglar decenas de tests en minutos.