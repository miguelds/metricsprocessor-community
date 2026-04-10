# 🧩 BLOQUE 3 — Kafka

## 1. ¿Cómo se garantiza el orden de los mensajes en Kafka?
El orden solo está garantizado dentro de una partición.

En tu proyecto:

Topic con 3 particiones

Listener con concurrency = 3

Cada hilo procesa una partición → orden garantizado por partición

## 2. ¿Qué es un consumer group?
Conjunto de consumidores que cooperan para leer un topic.

Ejemplo real:

java
@KafkaListener(groupId = "metricsprocessor-group")
Todos los listeners con ese groupId comparten el trabajo.

## 3. ¿Cómo reconsumir mensajes antiguos?
Tres formas:

Cambiar el groupId

Resetear offsets con CLI

Usar seek() manualmente

## 4. ¿Qué es una DLQ y cuándo usarla?
Dead Letter Queue: topic donde van los mensajes que fallan tras varios retries.

Ejemplo real:

java
new NewTopic("metrics-events.DLT", 3, (short) 1)
Se usa cuando:

El mensaje está corrupto

La lógica no puede procesarlo

No quieres bloquear la partición

## 5. ¿Cómo evitar efectos secundarios si un mensaje se procesa dos veces?
✔ Idempotencia:

Guardar por event.id

Comprobar si ya se procesó

No repetir operaciones externas

## 6. Diferencia entre at-least-once y exactly-once
✔ At-least-once (lo que tienes ahora)
Puede procesarse más de una vez

Nunca se pierde un mensaje

✔ Exactly-once
Kafka Streams o transacciones

Mucho más complejo

## 7. Atributos clave de un topic
Particiones

Factor de replicación

Retención

Cleanup policy

Min in-sync replicas

## 8. ¿Qué es el offset?
El “puntero” que indica qué mensaje va después.

En tu listener:

Si haces ack.acknowledge() → Kafka avanza el offset

Si no → reentrega el mensaje