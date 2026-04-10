Lo que hemos construido es un backend modular basado en DDD y arquitectura hexagonal.  
En lugar de un monolito clásico con capas mezcladas, dividimos el sistema en bounded contexts autónomos: stations, analytics, ingestion, metrics y audit.

Cada bounded context contiene su propio dominio, casos de uso, adaptadores y tests.  
Esto hace que el sistema sea fácil de navegar, fácil de extender y muy fácil de testear.

El dominio de métricas es rico: estaciones, sensores, lecturas, agregados, correlaciones y health scoring.  
Todo el dominio es puro Java, sin dependencias de Spring, lo que facilita el testing y la evolución.

La ingesta soporta REST, Kafka y gRPC.  
gRPC lo usamos para ingesta masiva en batch, lo que nos permite demostrar contract-first, versionado protobuf y ventajas de HTTP/2.

Para análisis en tiempo real usamos WebFlux, exponiendo un endpoint SSE que emite lecturas recientes de una estación.  
Esto nos permite hablar de programación reactiva, backpressure y cuándo usar WebFlux vs MVC.

La persistencia está modelada con JPA, usando relaciones LAZY/EAGER, evitando N+1 con EntityGraph y versionando la base de datos con Flyway.

Finalmente, cada bounded context tiene sus propios tests unitarios, de integración y funcionales, lo que refuerza la modularidad y facilita el onboarding.

En resumen: es un sistema moderno, escalable, mantenible y alineado con las mejores prácticas de DDD, hexagonal y Spring Boot 3.
