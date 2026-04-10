C4 — Nivel 1 (System Context)
md
+------------------------+
|   External Systems     |
|  (Kafka, Keycloak…)    |
+-----------+------------+
|
v
+------------------------+
|   MetricsProcessor     |
|------------------------|
| metrics  | audit       |
| ingestion| alerts      |
| shared   |             |
+------------------------+
|
v
+------------------------+
| PostgreSQL / Kafka     |
+------------------------+
C4 — Nivel 2 (Container View)
md
+-----------------------------------------------------------+
|                   MetricsProcessor                        |
|-----------------------------------------------------------|
|  metrics/      → API, casos de uso, dominio de métricas  |
|  audit/        → auditoría, logs, trazabilidad            |
|  ingestion/    → consumidores Kafka                       |
|  alerts/       → reglas y notificaciones (futuro)         |
|  shared/       → seguridad, excepciones, utils            |
+-----------------------------------------------------------+