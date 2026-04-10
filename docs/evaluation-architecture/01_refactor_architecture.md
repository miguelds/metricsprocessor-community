# 🧭 SenseStack MetricsProcessor — Plan de Refactorización Arquitectónica (Camino A)
**Objetivo:** Alinear el código con la arquitectura hexagonal + DDD + bounded contexts, eliminando todas las violaciones detectadas por ArchUnit.

---

# 📌 1. Problema: `application` depende de `api`
ArchUnit detecta que:

ingestion.application.ReadingIngestionServiceImpl
usa ingestion.api.dto.*

Código

Esto **rompe la arquitectura hexagonal**.

## 🎯 Objetivo
- La capa `application` NO debe conocer DTOs.
- Los DTOs pertenecen a `api` (adaptadores de entrada).
- La capa `application` debe trabajar con **modelos de dominio**.

## 🛠️ Acción
### 1.1. Crear modelos de dominio para ingestion
📁 `ingestion/domain/model/Reading.java` (ya existe)

Asegurar que contiene TODO lo necesario para representar una lectura.

### 1.2. Crear mapper API → Domain
📁 `ingestion/api/ReadingApiMapper.java`

```java
public class ReadingApiMapper {
    public static Reading toDomain(ReadingRequest dto) {
        return new Reading(
            dto.getReadingId(),
            dto.getStationId(),
            dto.getSensorType(),
            dto.getValue(),
            dto.getTimestamp()
        );
    }
}
1.3. Modificar el controlador
📁 ingestion/api/IngestionController.java

java
List<Reading> readings = request.getReadings()
    .stream()
    .map(ReadingApiMapper::toDomain)
    .toList();

BatchIngestionResult result = service.ingestBatch(readings);
1.4. Modificar el servicio application
📁 ingestion/application/ReadingIngestionServiceImpl.java

Ya NO recibe DTOs

Recibe List<Reading> (dominio)

Devuelve un resultado de dominio, no un DTO

Crear:

📁 ingestion/domain/model/BatchIngestionResult.java

java
public record BatchIngestionResult(int accepted, int rejected, List<ReadingError> errors) {}
1.5. El controlador convierte dominio → DTO
📁 ingestion/api/BatchIngestionResponseMapper.java

java
public class BatchIngestionResponseMapper {
    public static BatchIngestionResponse fromDomain(BatchIngestionResult result) {
        return BatchIngestionResponse.builder()
            .accepted(result.accepted())
            .rejected(result.rejected())
            .errors(result.errors().stream()
                .map(e -> new IngestionErrorItem(...))
                .toList())
            .build();
    }
}
📌 2. Problema: ingestion depende de metrics
ArchUnit detecta:

Código
MetricConsumer (ingestion.infrastructure.kafka)
    consume(MetricEvent)
Esto rompe los bounded contexts.

🎯 Objetivo
ingestion NO debe conocer el dominio de metrics.

ingestion solo debe consumir eventos genéricos, no clases de otro bounded context.

🛠️ Acción
2.1. Crear módulo de eventos compartidos
📁 shared/events/MetricEventPayload.java

java
public record MetricEventPayload(String stationId, String metricType, double value) {}
2.2. Modificar MetricProducer (metrics)
Serializa MetricEventPayload en vez de MetricEvent.

2.3. Modificar MetricConsumer (ingestion)
Deserializa MetricEventPayload

Elimina importaciones de metrics.domain.event.*

📌 3. Problema: analytics depende de stations
ArchUnit detecta más de 50 violaciones:

Código
analytics.application.AggregationOrchestrator
    usa StationRepository, SensorReadingRepository, Station, SensorType, etc.
Esto rompe los bounded contexts.

🎯 Objetivo
analytics NO debe conocer el dominio de stations.

analytics debe depender de puertos, no de repositorios concretos.

stations debe implementar esos puertos.

🛠️ Acción
3.1. Crear puertos en analytics
📁 analytics/domain/ports/StationDataProvider.java

java
public interface StationDataProvider {
    Optional<AnalyticsStation> findById(String id);
    void save(AnalyticsStation station);
}
📁 analytics/domain/ports/SensorReadingDataProvider.java

java
public interface SensorReadingDataProvider {
    List<AnalyticsSensorReading> findReadings(String stationId, Instant from, Instant to);
}
3.2. Crear modelos de dominio propios en analytics
📁 analytics/domain/model/AnalyticsStation.java  
📁 analytics/domain/model/AnalyticsSensorReading.java  
📁 analytics/domain/model/AnalyticsSnapshot.java

3.3. Crear adaptadores en stations
📁 stations/infrastructure/analytics/StationDataProviderImpl.java

java
@Component
@RequiredArgsConstructor
public class StationDataProviderImpl implements StationDataProvider {

    private final StationRepository stationRepository;

    @Override
    public Optional<AnalyticsStation> findById(String id) {
        return stationRepository.findById(id)
            .map(StationMapper::toAnalytics);
    }

    @Override
    public void save(AnalyticsStation station) {
        stationRepository.save(StationMapper.fromAnalytics(station));
    }
}
3.4. Modificar AggregationOrchestrator
Sustituir StationRepository → StationDataProvider

Sustituir SensorReadingRepository → SensorReadingDataProvider

Sustituir Station → AnalyticsStation

Sustituir SensorReading → AnalyticsSensorReading

📌 4. Problema: shared depende de módulos funcionales
ArchUnit detecta que shared podría depender de metrics, audit, ingestion…

🎯 Objetivo
shared debe ser estable

shared NO debe depender de bounded contexts

🛠️ Acción
Revisar imports en shared/config, shared/security, shared/api

Extraer cualquier dependencia a:

metrics

audit

ingestion

stations

analytics

Si hay dependencias, moverlas a:

Código
shared/adapters
o al módulo correspondiente.

📌 5. Actualizar ArchitectureTest
Una vez hecho todo lo anterior, las reglas se cumplirán.

🧪 6. Validación final
Ejecutar:

Código
make local-arch-test
Debe mostrar:

Código
BUILD SUCCESS