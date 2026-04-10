✅ 1. INSTRUCCIONES PARA EL ASISTENTE DE CÓDIGO
(Acciones exactas que debe ejecutar)
A continuación tienes la lista de acciones que el asistente debe realizar, paso a paso.

🟦 PASO 1 — Crear carpetas de tests dentro de cada bounded context
Para cada bounded context (audit, metrics, ingestion, shared), crear:

Código
test/
unit/
integration/
functional/
Ejemplo para audit:

Código
src/main/java/.../audit/test/unit/
src/main/java/.../audit/test/integration/
src/main/java/.../audit/test/functional/
🟩 PASO 2 — Mover los tests actuales a su bounded context correspondiente
AUDIT
Mover:

Código
src/test/java/.../audit/AuditFilterTest.java
→ src/main/java/.../audit/test/integration/AuditFilterTest.java

src/test/java/.../audit/AuditLogEntityTest.java
→ src/main/java/.../audit/test/unit/AuditLogEntityTest.java

src/test/java/.../audit/AuditLogRepositoryTest.java
→ src/main/java/.../audit/test/integration/AuditLogRepositoryTest.java

src/test/java/.../audit/AuditLogServiceTest.java
→ src/main/java/.../audit/test/unit/AuditLogServiceTest.java
METRICS
Mover:

Código
MetricControllerTest.java
→ metrics/test/functional/

MetricsControllerSecurityTest.java
→ metrics/test/functional/

RealJwtValidationTest.java
→ metrics/test/functional/

MetricServiceSpringTest.java
→ metrics/test/integration/

FunctionPredicateTest.java
RawReadingAggregationTest.java
RawReadingEventEqualityTest.java
RawReadingEventTest.java
→ metrics/test/unit/event/

MetricsProcessorTest.java
→ metrics/test/unit/service/

MetricsConfigSingletonTest.java
→ metrics/test/unit/config/

AverageStrategyTest.java
MaxStrategyTest.java
MetricStrategyParameterizedTest.java
MinStrategyTest.java
→ metrics/test/unit/strategy/
INGESTION
Mover:

Código
src/test/java/.../ingestion/infrastructure/kafka/*
→ src/main/java/.../ingestion/test/integration/kafka/
SHARED
Mover:

Código
src/test/java/.../shared/api/error/*
→ src/main/java/.../shared/test/unit/api/error/
ARCHITECTURE TEST
Mantener en su sitio:

Código
src/test/java/.../architecture/ArchitectureTest.java
🟧 PASO 3 — Actualizar los packages de cada test
Ejemplo:

Código
package net.migueldiez.sensestack.metricsprocessor.audit;
→
package net.migueldiez.sensestack.metricsprocessor.audit.test.unit;
El asistente debe actualizar:

package

imports

rutas relativas

🟨 PASO 4 — Eliminar las sub carpetas vacias que no contengan test de src/test/java/.../metricsprocessor
Una vez movidos los tests, las carpetas deben quedar vacías y pueden eliminarse.

🟥 PASO 5 — Ajustar el pom.xml para que Maven detecte tests en cualquier carpeta
Añadir:

xml
<build>
<testSourceDirectory>src</testSourceDirectory>

  <plugins>
    <plugin>
      <groupId>org.apache.maven.plugins</groupId>
      <artifactId>maven-surefire-plugin</artifactId>
      <version>3.2.5</version>
      <configuration>
        <includes>
          <include>**/*Test.java</include>
          <include>**/*Tests.java</include>
        </includes>
      </configuration>
    </plugin>
  </plugins>
</build>
Esto hace que Maven:

busque tests en cualquier subcarpeta

detecte tests dentro de cada bounded context

no dependa de src/test/java

🟫 PASO 6 — Ajustar Spring Boot para que cargue tests desde cualquier ruta
Spring Boot no necesita configuración adicional si los tests están en el classpath.

Pero como ahora los tests están en src/main/java/.../audit/test/..., debemos:

Opción A (recomendada):
Mover los tests a:

Código
src/test/java/net/.../audit/test/unit/...
Y mantener la estructura modular, pero dentro de src/test/java.

Esto es lo más limpio y estándar.

Opción B (si quieres tests dentro del bounded context real):
Añadir en pom.xml:

xml
<testSourceDirectory>src/main/java</testSourceDirectory>
Esto permite que Maven compile tests dentro de src/main/java.

Ambas opciones funcionan.

🧭 2. PLAN DE EJECUCIÓN PARA EL ASISTENTE
Aquí tienes el plan que debe seguir el asistente, en orden:

1. Crear carpetas de tests dentro de cada bounded context
   audit/test/unit, audit/test/integration, etc.

2. Mover cada test a su nueva ubicación
   Usar la lista exacta de movimientos.

3. Actualizar packages e imports
   El asistente debe corregir automáticamente:

package

imports

referencias rotas

4. Actualizar el pom.xml
   Añadir configuración de surefire.

5. Ejecutar todos los tests
   El asistente debe:

ejecutar mvn test

corregir cualquier fallo de import o ruta

6. Ejecutar ArchUnit
   Para validar que no hay dependencias cruzadas.

7. Commit final
   Mensaje sugerido:

Código
refactor: move tests into bounded contexts and enable modular test discovery
🌳 3. ÁRBOL FINAL ESPERADO (VALIDACIÓN)
md
audit/
├── api/
├── application/
├── domain/
├── infrastructure/
└── test
├── unit/
├── integration/
└── functional/

metrics/
├── api/
├── application/
├── domain/
├── infrastructure/
└── test
├── unit/
├── integration/
└── functional/

ingestion/
├── infrastructure/
└── test
├── unit/
├── integration/
└── functional/

shared/
├── api/
├── domain/
├── infrastructure/
├── security/
└── test
├── unit/
├── integration/
└── functional/

architecture/
└── ArchitectureTest.java