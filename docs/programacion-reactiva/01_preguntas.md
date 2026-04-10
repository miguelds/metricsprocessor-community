BLOQUE 9 — Programación Reactiva en SenseStack (Guía Completa)
Aquí tienes el bloque completo, listo para integrarlo en tu roadmap técnico.

9.1. Diferencia entre programación imperativa y reactiva
Imperativa (Spring MVC)
Un hilo por petición

Bloqueante

Fácil de razonar

Escala peor cuando hay muchas IO externas

Ideal para:

lógica de negocio

cálculos CPU-bound

servicios con baja latencia y pocas dependencias externas

Reactiva (Spring WebFlux)
No bloqueante

Basada en eventos

Usa un event-loop (como Node.js)

Escala muy bien con IO intensiva

Ideal para:

streaming

APIs de alto throughput

integraciones con Kafka, Mongo, Redis, websockets

9.2. ¿Qué es un Mono y un Flux?
Mono<T>
Representa 0 o 1 elemento.
Equivalente a un Optional<T> asíncrono.

Ejemplos:

obtener un usuario por ID

resultado de un cálculo

respuesta HTTP única

Flux<T>
Representa 0..N elementos.
Equivalente a un Stream<T> asíncrono.

Ejemplos:

stream de lecturas de sensores

stream de eventos Kafka

stream de métricas agregadas

9.3. ¿Qué es backpressure?
Es la capacidad del consumidor de decir:

“No puedo procesar tan rápido, mándame menos datos.”

En Reactor:

Flux soporta backpressure nativo

Mono no lo necesita (solo un valor)

En Kafka:

backpressure = control de offsets

WebFlux puede integrarse con Kafka sin bloquear

9.4. ¿Cuándo usar WebFlux vs MVC?
Usa Spring MVC cuando:
tu lógica es CPU-bound

usas JPA/Hibernate (bloqueante)

tienes pocos clientes concurrentes

necesitas simplicidad

Usa WebFlux cuando:
tu servicio es IO-bound

consumes APIs externas

haces streaming

quieres escalar a miles de conexiones

usas Mongo/Redis/Kafka reactivos

En SenseStack:
Ingestión gRPC → perfecto con Reactor

Streaming de lecturas → WebFlux encaja muy bien

Agregaciones CPU-bound → MVC o virtual threads

Kafka → Reactor Kafka encaja de lujo

9.5. Virtual Threads vs Modelo Reactivo
Virtual Threads (Project Loom)
Modelo imperativo

No bloqueante a nivel de kernel

Fácil de usar

Ideal para migrar código existente

Perfecto para JPA, JDBC, lógica de negocio

Modelo Reactivo (Reactor)
No bloqueante

Basado en event-loop

Más complejo

Ideal para streaming, websockets, Kafka, IO intensiva

Regla de oro:
Si tu código es CPU-bound → Virtual Threads  
Si tu código es IO-bound → Reactor/WebFlux

🧪 ¿Cómo encaja esto en SenseStack?
Tu arquitectura ya tiene:

gRPC

Kafka

API REST

agregaciones

streaming de estaciones

Esto te permite introducir reactividad sin romper nada.

Aquí tienes un plan para integrarlo.