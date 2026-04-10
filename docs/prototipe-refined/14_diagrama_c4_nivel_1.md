# 🧱 Diagrama C4 — Nivel 1 (System Context)

## Sistema: SenseStack MetricsProcessor

**Propósito:** procesar, almacenar, agregar y exponer métricas IoT de estaciones (ESP32) para análisis y monitorización.

---

## Actores

- **Farmer / Agrónomo**  
  Consulta métricas y salud de estaciones.

- **Dispositivos IoT (ESP32)**  
  Envían lecturas de sensores.

- **Sistemas externos / Integraciones**  
  Consumen métricas agregadas, eventos, APIs.

---

## Sistemas

- **SenseStack MetricsProcessor** (este sistema)
- **Base de datos PostgreSQL**
- **Kafka**
- **Keycloak / IAM** (si aplica)
- **Frontend / Dashboard** (externo)

---

## Relaciones (texto)

- Dispositivos IoT → (gRPC/REST/Kafka) → MetricsProcessor
- MetricsProcessor → PostgreSQL (persistencia)
- MetricsProcessor → Kafka (eventos de dominio)
- MetricsProcessor → Frontend (REST)
- Keycloak → MetricsProcessor (tokens JWT para seguridad)

