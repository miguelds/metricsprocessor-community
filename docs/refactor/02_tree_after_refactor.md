src/
├── main
│   ├── java
│   │   └── net
│   │       └── migueldiez
│   │           └── sensestack
│   │               └── metricsprocessor
│   │                   ├── shared
│   │                   │   ├── api
│   │                   │   │   └── error
│   │                   │   │       ├── ApiError.java
│   │                   │   │       ├── BusinessException.java
│   │                   │   │       └── GlobalExceptionHandler.java
│   │                   │   ├── config
│   │                   │   │   └── MetricsprocessorApplication.java
│   │                   │   ├── domain
│   │                   │   ├── infrastructure
│   │                   │   └── security
│   │                   │
│   │                   ├── audit
│   │                   │   ├── api
│   │                   │   │   ├── AuditAdminController.java
│   │                   │   │   └── dto
│   │                   │   │       └── AuditLogResponse.java
│   │                   │   ├── application
│   │                   │   │   └── AuditLogService.java
│   │                   │   ├── domain
│   │                   │   │   ├── AuditLog.java
│   │                   │   │   ├── AuditLogRepository.java
│   │                   │   │   └── AuditLogSpecs.java
│   │                   │   └── infrastructure
│   │                   │       └── web
│   │                   │           └── AuditFilter.java
│   │                   │
│   │                   ├── metrics
│   │                   │   ├── api
│   │                   │   │   ├── MetricController.java
│   │                   │   │   └── dto
│   │                   │   │       ├── BoundedComputeRequest.java
│   │                   │   │       ├── ComputeRequest.java
│   │                   │   │       └── ComputeResponse.java
│   │                   │   ├── application
│   │                   │   │   ├── MetricMaxService.java
│   │                   │   │   └── MetricService.java
│   │                   │   ├── domain
│   │                   │   │   ├── config
│   │                   │   │   │   └── MetricsConfigSingleton.java
│   │                   │   │   ├── event
│   │                   │   │   │   ├── Payload.java
│   │                   │   │   │   ├── RawReadingEvent.java
│   │                   │   │   │   └── MetricEvent.java
│   │                   │   │   ├── service
│   │                   │   │   │   └── MetricProcessor.java
│   │                   │   │   └── strategy
│   │                   │   │       ├── AverageStrategy.java
│   │                   │   │       ├── MaxStrategy.java
│   │                   │   │       ├── MetricStrategy.java
│   │                   │   │       └── MinStrategy.java
│   │                   │   └── infrastructure
│   │                   │       └── kafka
│   │                   │           └── MetricProducer.java
│   │                   │
│   │                   ├── ingestion
│   │                   │   ├── api
│   │                   │   ├── application
│   │                   │   ├── domain
│   │                   │   └── infrastructure
│   │                   │       └── kafka
│   │                   │           └── MetricConsumer.java
│   │                   │
│   │                   └── cli
│   │                       └── Main.java
│   │
│   └── resources
│       ├── application.yml
│       ├── db
│       │   └── migration
│       │       └── V1__create_audit_log.sql
│       ├── static
│       └── templates
│
└── test
├── java
│   └── net
│       └── migueldiez
│           └── sensestack
│               └── metricsprocessor
│                   ├── shared
│                   │   └── api
│                   │       └── error
│                   │           └── GlobalExceptionHandlerTest.java (si lo creas)
│                   │
│                   ├── audit
│                   │   ├── AuditFilterTest.java
│                   │   ├── AuditLogEntityTest.java
│                   │   ├── AuditLogRepositoryTest.java
│                   │   └── AuditLogServiceTest.java
│                   │
│                   ├── metrics
│                   │   ├── api
│                   │   │   ├── MetricControllerTest.java
│                   │   │   ├── MetricsControllerSecurityTest.java
│                   │   │   ├── RealJwtValidationTest.java
│                   │   │   ├── TestAuthUtils.java
│                   │   │   └── TestSecurityConfig.java
│                   │   ├── application
│                   │   │   └── MetricServiceSpringTest.java
│                   │   └── domain
│                   │       ├── event
│                   │       │   ├── FunctionPredicateTest.java
│                   │       │   ├── RawReadingAggregationTest.java
│                   │       │   ├── RawReadingEventEqualityTest.java
│                   │       │   └── RawReadingEventTest.java
│                   │       ├── service
│                   │       │   └── MetricsProcessorTest.java
│                   │       ├── singleton
│                   │       │   └── MetricsConfigSingletonTest.java
│                   │       └── strategy
│                   │           ├── AverageStrategyTest.java
│                   │           ├── MaxStrategyTest.java
│                   │           ├── MetricStrategyParameterizedTest.java
│                   │           └── MinStrategyTest.java
│                   │
│                   ├── ingestion
│                   │   └── infrastructure
│                   │       └── kafka
│                   │           └── MetricConsumerTest.java (si lo creas)
│                   │
│                   ├── architecture
│                   │   └── ArchitectureTest.java
│                   │
│                   ├── MetricsprocessorApplicationTests.java
│                   ├── TestcontainersConfiguration.java
│                   └── TestMetricsprocessorApplication.java
│
└── resources
├── application-experimental.yml
├── application.properties
└── application-test.yml
