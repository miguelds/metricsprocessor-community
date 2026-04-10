# ❌ Anti‑Patrones que NO deben entrar en MetricsProcessor

Este documento define los anti‑patrones que deben evitarse para mantener la arquitectura modular, limpia y sostenible del sistema.

---

# 🧱 1. Anti‑patrones de Arquitectura

## ❌ 1.1. Dependencias cruzadas entre bounded contexts
Ejemplo:
- `analytics` llamando directamente a repositorios de `stations`
- `metrics` accediendo a entidades JPA de `stations`

**Por qué es malo:** rompe los límites del dominio, acopla módulos y hace imposible escalar o extraer microservicios.

---

## ❌ 1.2. Lógica de negocio en controladores REST o gRPC
Ejemplo:
```java
@GetMapping("/aggregate")
public void aggregate() {
    // lógica de agregación aquí
}
Por qué es malo: mezcla capas, dificulta testing, rompe hexagonal.

❌ 1.3. Lógica de infraestructura en el dominio
Ejemplo:

Entidades del dominio anotadas con @Service, @Component, @Repository

Value Objects con dependencias de Spring

Por qué es malo: el dominio deja de ser puro y testable.

❌ 1.4. Repositorios de dominio devolviendo entidades JPA
Ejemplo:

java
public SensorReadingEntity find(...);
Por qué es malo: filtra infraestructura hacia el dominio.

❌ 1.5. “Atajos” entre módulos
Ejemplo:

Importar clases de otro bounded context “porque es más fácil”

Reutilizar DTOs de otro módulo

Por qué es malo: crea acoplamiento accidental.

🧩 2. Anti‑patrones de Dominio (DDD)
❌ 2.1. Entidades anémicas
Entidades que solo tienen getters/setters sin invariantes ni comportamiento.

Por qué es malo: el dominio pierde expresividad y se convierte en un CRUD glorificado.

❌ 2.2. Servicios de dominio con lógica de infraestructura
Ejemplo:

java
public class AggregationService {
    @Autowired
    KafkaTemplate kafka;
}
Por qué es malo: rompe hexagonal y hace imposible testear.

❌ 2.3. Value Objects mutables
Ejemplo:

java
class SensorReading { double value; void setValue(...) }
Por qué es malo: rompe invariantes y genera bugs difíciles de rastrear.

❌ 2.4. Usar tipos primitivos donde debería haber Value Objects
Ejemplo:

String stationId en vez de StationId

double value en vez de Temperature, Humidity, etc.

Por qué es malo: pierde semántica y validación.

🚀 3. Anti‑patrones en Application Layer
❌ 3.1. Casos de uso con lógica de negocio
Ejemplo:

java
if (value > threshold) { ... } // lógica de dominio
Por qué es malo: mezcla capas y rompe DDD.

❌ 3.2. Casos de uso que devuelven entidades JPA
Por qué es malo: filtra infraestructura hacia la API.

❌ 3.3. Servicios de aplicación que llaman a otros servicios de aplicación
Por qué es malo: crea acoplamiento circular.

🗄️ 4. Anti‑patrones de Persistencia
❌ 4.1. EAGER por defecto
Por qué es malo: carga masiva de datos, N+1, rendimiento pobre.

❌ 4.2. Consultas N+1 no controladas
Por qué es malo: degradación silenciosa del rendimiento.

❌ 4.3. Modificar migraciones Flyway ya aplicadas
Por qué es malo: rompe entornos, staging y producción.

❌ 4.4. Repositorios que devuelven entidades JPA directamente a la API
Por qué es malo: expone detalles internos.

🌐 5. Anti‑patrones de API (REST/gRPC)
❌ 5.1. Usar entidades JPA como DTOs
Por qué es malo: expone estructura interna, rompe versionado.

❌ 5.2. Endpoints REST que devuelven estructuras no versionadas
Por qué es malo: breaking changes inevitables.

❌ 5.3. gRPC sin contract‑first
Por qué es malo: rompe compatibilidad entre clientes.

🔐 6. Anti‑patrones de Seguridad
❌ 6.1. Validar JWT manualmente
Por qué es malo: inseguro y propenso a errores.

❌ 6.2. Exponer excepciones internas al cliente
Por qué es malo: fuga de información sensible.

🧪 7. Anti‑patrones de Testing
❌ 7.1. Tests que mockean el dominio
Por qué es malo: los tests dejan de validar comportamiento real.

❌ 7.2. Tests que dependen entre sí
Por qué es malo: resultados inconsistentes.

❌ 7.3. Tests funcionales sin Testcontainers
Por qué es malo: no reproducen entorno real.

⚙️ 8. Anti‑patrones de Calidad
❌ 8.1. Código comentado
Por qué es malo: ruido y deuda técnica.

❌ 8.2. Imports sin usar
Por qué es malo: reduce claridad.

❌ 8.3. Duplicación de lógica
Por qué es malo: inconsistencias y bugs.

🧭 9. Anti‑patrones de Equipo
❌ 9.1. PRs gigantes sin revisión incremental
Por qué es malo: imposible de revisar correctamente.

❌ 9.2. No documentar decisiones arquitectónicas
Por qué es malo: pérdida de contexto y conocimiento.

❌ 9.3. No seguir el checklist de PRs
Por qué es malo: degradación progresiva del sistema.

✔ Resultado esperado
Si evitamos estos anti‑patrones:

la arquitectura se mantiene limpia,

el dominio sigue siendo expresivo,

el sistema escala sin fricción,

y el onboarding de nuevos desarrolladores es inmediato.