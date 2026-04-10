.PHONY: help docker-build docker-up docker-down docker-logs docker-rebuild local-run local-test local-test-unit local-test-integration local-test-api local-test-functional local-jacoco-report local-reporting clean local-maven-deps docker-maven-deps

# Docker commands
docker-build:
	docker-compose build metrics-processor

docker-test:
	docker-compose build metrics-processor
	docker-compose run --rm metrics-processor ./mvnw clean test

docker-test-no-build:
	docker-compose run --rm metrics-processor ./mvnw clean test

docker-maven-deps:
	docker-compose run --rm metrics-processor ./mvnw dependency:go-offline

docker-up:
	docker-compose up -d

docker-down:
	docker-compose down

docker-down-volumes:
	docker-compose down -v

docker-logs:
	docker-compose logs -f metrics-processor

docker-logs-all:
	docker-compose logs -f

docker-rebuild:
	docker-compose up -d --build metrics-processor

docker-restart:
	docker-compose restart metrics-processor

docker-ps:
	docker-compose ps

# Local development commands
local-run:
	./mvnw spring-boot:run

local-maven-deps:
	./mvnw dependency:go-offline

test:
	./mvnw clean test

# --- Generic test types ---
local-test-unit:
	./mvnw test -Dtest="*.*.unit.**.*Test"

local-test-integration:
	./mvnw test -Dtest="*.*.integration.**.*Test,*.*.integration.**.*IT"

local-test-functional:
	./mvnw test -Dtest="*.*.functional.**.*Test"

local-test-api:
	./mvnw test -Dtest="*.*.api.**.*Test"

# --- Bounded Context: Metrics ---
test-metrics:
	./mvnw test -Dtest="net.migueldiez.sensestack.metricsprocessor.metrics.**.*"

test-metrics-unit:
	./mvnw test -Dtest="net.migueldiez.sensestack.metricsprocessor.metrics.**.unit.**.*Test"

test-metrics-integration:
	./mvnw test -Dtest="net.migueldiez.sensestack.metricsprocessor.metrics.**.integration.**.*Test,net.migueldiez.sensestack.metricsprocessor.metrics.**.integration.**.*IT"

test-metrics-functional:
	./mvnw test -Dtest="net.migueldiez.sensestack.metricsprocessor.metrics.**.functional.**.*Test"

# --- Bounded Context: Ingestion ---
test-ingestion:
	./mvnw test -Dtest="net.migueldiez.sensestack.metricsprocessor.ingestion.**.*"

test-ingestion-unit:
	./mvnw test -Dtest="net.migueldiez.sensestack.metricsprocessor.ingestion.**.unit.**.*Test"

test-ingestion-integration:
	./mvnw test -Dtest="net.migueldiez.sensestack.metricsprocessor.ingestion.**.integration.**.*Test,net.migueldiez.sensestack.metricsprocessor.ingestion.**.integration.**.*IT"

test-ingestion-functional:
	./mvnw test -Dtest="net.migueldiez.sensestack.metricsprocessor.ingestion.**.functional.**.*Test"

# --- Bounded Context: Sensors ---
test-sensors:
	./mvnw test -Dtest="net.migueldiez.sensestack.metricsprocessor.sensors.**.*"

test-sensors-unit:
	./mvnw test -Dtest="net.migueldiez.sensestack.metricsprocessor.sensors.**.unit.**.*Test"

test-sensors-integration:
	./mvnw test -Dtest="net.migueldiez.sensestack.metricsprocessor.sensors.**.integration.**.*Test,net.migueldiez.sensestack.metricsprocessor.sensors.**.integration.**.*IT"

# --- Bounded Context: Stations ---
test-stations:
	./mvnw test -Dtest="net.migueldiez.sensestack.metricsprocessor.stations.**.*"

test-stations-unit:
	./mvnw test -Dtest="net.migueldiez.sensestack.metricsprocessor.stations.**.unit.**.*Test"

test-stations-integration:
	./mvnw test -Dtest="net.migueldiez.sensestack.metricsprocessor.stations.**.integration.**.*Test,net.migueldiez.sensestack.metricsprocessor.stations.**.integration.**.*IT"

test-stations-functional:
	./mvnw test -Dtest="net.migueldiez.sensestack.metricsprocessor.stations.**.functional.**.*Test"

# --- Bounded Context: Audit ---
test-audit:
	./mvnw test -Dtest="net.migueldiez.sensestack.metricsprocessor.audit.**.*"

test-audit-unit:
	./mvnw test -Dtest="net.migueldiez.sensestack.metricsprocessor.audit.**.unit.**.*Test"

test-audit-integration:
	./mvnw test -Dtest="net.migueldiez.sensestack.metricsprocessor.audit.**.integration.**.*Test,net.migueldiez.sensestack.metricsprocessor.audit.**.integration.**.*IT"

# --- Bounded Context: Analytics ---
test-analytics:
	./mvnw test -Dtest="net.migueldiez.sensestack.metricsprocessor.analytics.**.*"

local-arch-test:
	mvn -q test -Dtest=ArchitectureTest

local-jacoco-report:
	./mvnw jacoco:prepare-agent test jacoco:report

# Reporting (Architecture & Quality Reports dashboard)
local-reporting:
	./mvnw clean verify

local-package:
	./mvnw clean package

local-package-skip-tests:
	./mvnw clean package -DskipTests

# Cleanup
clean:
	./mvnw clean
	docker-compose down -v

# Infrastructure only (Kafka, Zookeeper, Kafka-UI)
infra-up:
	docker-compose up -d zookeeper kafka kafka-ui

infra-down:
	docker-compose stop zookeeper kafka kafka-ui

# Help
help:
	@echo "=== Metrics Processor - Comandos disponibles ==="
	@echo ""
	@echo "Docker:"
	@echo "  docker-build          - Construir imagen de metrics-processor"
	@echo "  docker-test           - Construir imagen y ejecutar tests en Docker (usa Testcontainers via socket)"
	@echo "  docker-test-no-build  - Ejecutar tests en Docker sin reconstruir imagen"
	@echo "  docker-maven-deps     - Descargar dependencias Maven dentro del contenedor"
	@echo "  docker-up             - Levantar todos los servicios"
	@echo "  docker-down           - Detener todos los servicios"
	@echo "  docker-down-volumes   - Detener servicios y eliminar volúmenes"
	@echo "  docker-logs           - Ver logs de metrics-processor"
	@echo "  docker-logs-all       - Ver logs de todos los servicios"
	@echo "  docker-rebuild        - Reconstruir y reiniciar metrics-processor"
	@echo "  docker-restart        - Reiniciar metrics-processor"
	@echo "  docker-ps             - Listar servicios activos"
	@echo ""
	@echo "Desarrollo local:"
	@echo "  local-run             - Ejecutar aplicación localmente"
	@echo "  local-maven-deps      - Descargar dependencias Maven localmente"
	@echo "  test                  - Ejecutar todos los tests (usa Testcontainers)"
	@echo "  local-test-unit       - Ejecutar todos los tests unitarios"
	@echo "  local-test-integration - Ejecutar todos los tests de integración"
	@echo "  local-test-functional - Ejecutar todos los tests funcionales"
	@echo ""
	@echo "Tests por Bounded Context (metrics, ingestion, sensors, stations, audit, analytics):"
	@echo "  test-<context>        - Ejecutar todos los tests de un contexto"
	@echo "  test-<context>-unit   - Ejecutar tests unitarios de un contexto"
	@echo "  test-<context>-int    - Ejecutar tests de integración de un contexto"
	@echo "  test-<context>-func   - Ejecutar tests funcionales de un contexto"
	@echo "  (ej: make test-metrics-unit, make test-ingestion-func)"
	@echo ""
	@echo "Otros tests y reportes:"
	@echo "  local-test-api        - Ejecutar solo tests de API"
	@echo "  local-jacoco-report   - Generar reporte de cobertura"
	@echo "  local-reporting       - Generar todos los informes (JaCoCo, ArchUnit, SpotBugs, Checkstyle, CPD)"
	@echo "  local-package         - Compilar proyecto con tests"
	@echo "  local-package-skip-tests - Compilar sin ejecutar tests"
	@echo ""
	@echo "Infraestructura:"
	@echo "  infra-up              - Levantar solo Kafka y Zookeeper"
	@echo "  infra-down            - Detener Kafka y Zookeeper"
	@echo ""
	@echo "Limpieza:"
	@echo "  clean                 - Limpiar proyecto y contenedores"

.DEFAULT_GOAL := help
