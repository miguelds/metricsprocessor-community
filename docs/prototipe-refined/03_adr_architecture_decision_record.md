# ADR-001 — Adopción de Arquitectura Modular con Bounded Contexts

## Estado
Aceptado — Febrero 2026

## Contexto
El sistema original crecía en complejidad y mezclaba responsabilidades entre capas.  
Era difícil:

- navegar el código
- testear bounded contexts aislados
- extender el dominio
- incorporar nuevas funcionalidades (gRPC, WebFlux, Kafka)
- permitir onboarding rápido de nuevos desarrolladores o IA

## Decisión
Adoptamos una arquitectura basada en:

- **DDD + Hexagonal**
- **Bounded Contexts explícitos**
- **Package-by-Component**
- **Tests dentro de cada bounded context**
- **Infraestructura desacoplada (JPA, Kafka, gRPC)**

## Consecuencias Positivas
- Navegación clara del dominio
- Escalabilidad funcional
- Tests más cercanos al código que prueban
- Facilidad para añadir nuevos módulos
- Mejor onboarding para humanos y agentes de IA
- Aislamiento de dependencias entre bounded contexts
- Preparado para microservicios si se desea en el futuro

## Consecuencias Negativas
- Mayor número de carpetas
- Requiere disciplina para mantener límites
- Requiere ArchUnit para evitar dependencias cruzadas

## Alternativas Consideradas
- Package-by-layer (descartado por acoplamiento)
- Monolito clásico Spring (descartado por falta de modularidad)  
