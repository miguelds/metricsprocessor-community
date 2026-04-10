# 🛠️ Primera lista de implementación — Integración SenseStack

## 1. Crear nuevos bounded contexts
- Crear carpetas:
    - `stations/{domain,application,infrastructure,config,test}`
    - `analytics/{application,infrastructure,test}`
    - `ingestion/{application,infrastructure,test}`

## 2. Migrar dominio SenseStack → stations/domain
Mover:
- Station.java
- SensorReading.java
- SensorType.java
- AggregateMetrics.java
- CorrelationMatrix.java
- StationHealthScore.java
- StationAggregateSnapshot.java

## 3. Migrar repositorios → stations/domain/repository
Mover:
- StationRepository.java
- SensorReadingRepository.java

## 4. Migrar servicios de dominio → stations/domain/services
Mover:
- AggregationService.java
- CorrelationService.java
- HealthScoreService.java

## 5. Migrar eventos → stations/domain/events
Mover:
- ReadingIngested.java
- StationAggregated.java

## 6. Migrar infraestructura JPA → stations/infrastructure/persistence
Mover:
- StationRepositoryJpa.java
- SensorReadingEntity.java
- SensorReadingRepositoryJpa.java
- SensorReadingJpaSpringRepository.java

## 7. Migrar capa de aplicación → analytics/application
Mover:
- IngestReadingCommand.java
- RunAggregationCommand.java
- ReadingIngestionService.java
- AggregationOrchestrator.java

## 8. Migrar infraestructura de eventos → analytics/infrastructure
Mover:
- DomainEventPublisher.java
- KafkaDomainEventPublisher.java
- ScheduledAggregationJob.java

## 9. Añadir gRPC ingestion → ingestion/infrastructure/grpc
Crear:
- reading_ingestion.proto
- ReadingIngestionGrpcService.java

## 10. Añadir batch ingestion → ingestion/application
Crear:
- BatchIngestionService.java

## 11. Añadir Kafka ingestion → ingestion/infrastructure/kafka
Crear:
- KafkaIngestionProducer.java

## 12. Extender metrics/api con endpoints agregados
Crear:
- MetricsAggregationController.java

## 13. Añadir endpoint reactivo WebFlux
Crear:
- StationReadingsStreamController.java

## 14. Crear migraciones Flyway
Crear:
- V2__create_station_tables.sql
- V3__create_sensor_tables.sql
- V4__create_reading_tables.sql

## 15. Reorganizar tests por bounded context
Mover tests a:
- stations/test/{unit,integration,functional}
- analytics/test/{unit,integration,functional}
- ingestion/test/{unit,integration,functional}
- metrics/test/{unit,integration,functional}
- audit/test/{unit,integration,functional}
