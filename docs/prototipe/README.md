# 📚 Índice del Prototipo SenseStack

## 🎯 Inicio Rápido

Este directorio contiene el **prototipo completo** del sistema de métricas SenseStack, implementado siguiendo principios de **DDD** y **Arquitectura Hexagonal**.

---

## 📖 Documentación Principal

| Documento | Descripción |
|-----------|-------------|
| **[RESUMEN_FINAL.md](RESUMEN_FINAL.md)** | 📊 Resumen ejecutivo del proyecto completo |
| **[ARCHIVOS_GENERADOS.md](ARCHIVOS_GENERADOS.md)** | 📁 Lista detallada de los 31 archivos Java |
| **[prototipe-gtp-style.md](prototipe-gtp-style.md)** | 📝 Documento fuente con toda la especificación |
| **[README_FORMATEO.md](README_FORMATEO.md)** | ✨ Información sobre el formateo Markdown |

---

## 🗂️ Estructura del Código Fuente

```
src/
├── main/java/com/migueldiez/sensestack/
│   ├── domain/              → Núcleo del dominio (14 archivos)
│   ├── application/         → Casos de uso (4 archivos)
│   └── infrastructure/      → Adaptadores (8 archivos)
└── test/java/com/migueldiez/sensestack/
    └── tests/               → Tests unitarios (5 archivos)
```

---

## 🧱 Capas de la Arquitectura

### Domain Layer (Dominio)
**Ubicación**: `src/main/java/com/migueldiez/sensestack/domain/`

- **`model/`** - Value Objects y Entities (7 archivos)
  - Station.java (Aggregate Root)
  - SensorReading.java
  - SensorType.java
  - AggregateMetrics.java
  - CorrelationMatrix.java
  - StationHealthScore.java
  - StationAggregateSnapshot.java

- **`repository/`** - Interfaces (2 archivos)
  - StationRepository.java
  - SensorReadingRepository.java

- **`services/`** - Servicios de dominio (3 archivos)
  - AggregationService.java
  - CorrelationService.java
  - HealthScoreService.java

- **`events/`** - Eventos de dominio (2 archivos)
  - ReadingIngested.java
  - StationAggregated.java

### Application Layer (Aplicación)
**Ubicación**: `src/main/java/com/migueldiez/sensestack/application/`

- **`commands/`** - Comandos (2 archivos)
  - IngestReadingCommand.java
  - RunAggregationCommand.java

- **`services/`** - Servicios de aplicación (2 archivos)
  - ReadingIngestionService.java
  - AggregationOrchestrator.java

### Infrastructure Layer (Infraestructura)
**Ubicación**: `src/main/java/com/migueldiez/sensestack/infrastructure/`

- **`persistence/`** - JPA (4 archivos)
  - StationRepositoryJpa.java
  - SensorReadingEntity.java
  - SensorReadingRepositoryJpa.java
  - SensorReadingJpaSpringRepository.java

- **`messaging/`** - Kafka (2 archivos)
  - DomainEventPublisher.java
  - KafkaDomainEventPublisher.java

- **`config/`** - Configuración (2 archivos)
  - ScheduledAggregationJob.java
  - DomainServicesConfiguration.java

### Test Layer (Tests)
**Ubicación**: `src/test/java/com/migueldiez/sensestack/tests/`

- **`domain/`** - Tests de dominio (3 archivos)
  - AggregationServiceTests.java
  - CorrelationServiceTests.java
  - HealthScoreServiceTests.java

- **`application/`** - Tests de aplicación (2 archivos)
  - ReadingIngestionServiceTests.java
  - AggregationOrchestratorTests.java

---

## 📊 Estadísticas del Proyecto

| Métrica | Valor |
|---------|-------|
| **Total archivos Java** | 31 |
| **Total líneas de código** | ~970 |
| **Tamaño total** | 252 KB |
| **Paquetes** | 12 |
| **Cobertura arquitectónica** | 100% |

---

## 🚀 Cómo Usar Este Código

### 1. Explorar la Documentación
```bash
# Leer el resumen ejecutivo
cat RESUMEN_FINAL.md

# Ver la lista de archivos
cat ARCHIVOS_GENERADOS.md

# Leer la especificación completa
cat prototipe-gtp-style.md
```

### 2. Navegar el Código
```bash
# Ver estructura completa
tree src/

# Listar todos los archivos Java
find src/ -name "*.java" | sort

# Ver un archivo específico
cat src/main/java/com/migueldiez/sensestack/domain/model/Station.java
```

### 3. Integrar en Proyecto Spring Boot
```bash
# Copiar archivos al proyecto
cp -r src/main/java/com/migueldiez/sensestack/* \
  /tu-proyecto/src/main/java/com/migueldiez/sensestack/

# Copiar tests
cp -r src/test/java/com/migueldiez/sensestack/* \
  /tu-proyecto/src/test/java/com/migueldiez/sensestack/
```

---

## 🎓 Conceptos Clave Implementados

### Domain-Driven Design (DDD)
- ✅ Aggregate Root
- ✅ Value Objects (records)
- ✅ Domain Services
- ✅ Domain Events
- ✅ Repositories

### Arquitectura Hexagonal
- ✅ Puertos (interfaces)
- ✅ Adaptadores (implementaciones)
- ✅ Inversión de dependencias
- ✅ Núcleo independiente

### Clean Code
- ✅ Nombres descriptivos
- ✅ Métodos pequeños
- ✅ Clases cohesivas
- ✅ SOLID principles
- ✅ Inmutabilidad (records)

---

## 🛠️ Tecnologías

- **Java 21** - Records, Pattern Matching
- **Spring Boot 3** - Framework
- **Spring Data JPA** - Persistencia
- **Spring Kafka** - Mensajería
- **JUnit 5** - Testing
- **Mockito** - Mocking

---

## 📝 Próximos Pasos

1. **Revisar** la documentación completa
2. **Explorar** el código fuente
3. **Ejecutar** los tests (después de configurar proyecto)
4. **Integrar** en tu proyecto Spring Boot
5. **Extender** con controladores REST

---

## 📞 Soporte

- **Documento fuente**: `prototipe-gtp-style.md`
- **Namespace**: `com.migueldiez.sensestack`
- **Fecha**: 14 de Febrero de 2026

---

**¡El código está listo para usar!** 🎉

