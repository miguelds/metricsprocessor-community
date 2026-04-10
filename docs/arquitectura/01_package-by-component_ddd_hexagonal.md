src/main/java/net/migueldiez/sensestack/metricsprocessor
│
├── shared/                         # Infraestructura y utilidades comunes
│   ├── api/
│   ├── domain/
│   ├── infrastructure/
│   ├── security/
│   └── config/
│
├── metrics/                        # Bounded Context: Métricas
│   ├── api/                        # Controladores REST
│   ├── application/                # Casos de uso
│   ├── domain/                     # Entidades, agregados, servicios de dominio
│   ├── infrastructure/             # Adaptadores (DB, Kafka, etc.)
│   └── config/
│
├── audit/                          # Bounded Context: Auditoría
│   ├── api/
│   ├── application/
│   ├── domain/
│   ├── infrastructure/
│   └── config/
│
├── ingestion/                      # Bounded Context: Ingestión Kafka
│   ├── api/
│   ├── application/
│   ├── domain/
│   ├── infrastructure/
│   └── config/
│
└── alerts/                         # Bounded Context: Alertas (futuro)
├── api/
├── application/
├── domain/
├── infrastructure/
└── config/
