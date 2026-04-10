# 📘 Preguntas y Respuestas de Práctica — Bloques 1, 2 y 3

Este documento contiene preguntas típicas de entrevista técnica y respuestas claras, concisas y basadas en el proyecto `metricsprocessor` (Kafka + Spring Boot).

---

# 🧩 BLOQUE 1 — Java Avanzado, POO, Streams y Patrones

---

## ❓ ¿Cuáles son los principios básicos de la POO y cómo los aplicas en tu código?

### ✔ Encapsulación
Ocultar detalles internos.  
**Ejemplo:**
```java
private final KafkaTemplate<String, Object> kafkaTemplate;
✔ Abstracción
Modelar conceptos del dominio.
Ejemplo:

java
public record MetricEvent(String id, double[] values, double result) {}
✔ Herencia
Reutilizar comportamiento.
Ejemplo:

java
public class KafkaErrorHandler extends DefaultErrorHandler
✔ Polimorfismo
Mismo método, distintas implementaciones.
Ejemplo conceptual:

java
interface MetricStrategy { double compute(double[] values); }
❓ Explícame cómo implementarías el patrón Singleton en Java puro.
java
public class Singleton {
    private static final Singleton INSTANCE = new Singleton();
    private Singleton() {}
    public static Singleton getInstance() { return INSTANCE; }
}
En Spring no hace falta: los beans son singleton por defecto.

❓ ¿Qué problema resuelve el patrón Strategy? ¿Cómo lo implementarías?
Evita if/else gigantes cuando hay múltiples formas de hacer algo.

java
interface MetricStrategy { double compute(double[] values); }
class AverageStrategy implements MetricStrategy { ... }
class MaxStrategy implements MetricStrategy { ... }
Permite cambiar la estrategia sin tocar el código cliente.

❓ Diferencia entre Function y Predicate.
Tipo	Firma	Devuelve	Uso
FunctionT,R>	R apply(T t)	un valor	transformar
Predicate	boolean test(T t)	true/false	filtrar
❓ ¿Cómo agruparías una lista por un atributo usando Streams?
java
Map<String, List<User>> grouped =
    users.stream().collect(Collectors.groupingBy(User::role));
❓ ¿Qué novedades relevantes tiene Java 17/21 respecto a Java 8?
Records (usados en tu proyecto)

Pattern matching

Switch expressions

Text blocks

Sealed classes

Mejoras del GC

🧩 BLOQUE 2 — Spring Boot Profundo
❓ ¿Cómo se define un bean en Spring?
✔ Por anotación
java
@Component
@Service
@Repository
✔ Por configuración
java
@Configuration
public class KafkaTopicConfig {
    @Bean
    public NewTopic metricsTopic() { ... }
}
❓ Diferencia entre @Primary y @Qualifier.
@Primary → bean por defecto cuando hay varios.

@Qualifier → seleccionar explícitamente un bean.

❓ ¿Para qué sirven los profiles?
Activan beans/configuración según el entorno.

java
@Profile("dev")
@Bean
public DataSource devDataSource() { ... }
❓ ¿Cómo condicionarías la creación de un bean a una propiedad?
java
@ConditionalOnProperty(name = "metrics.enabled", havingValue = "true")
@Bean
public MetricService metricService() { ... }
❓ ¿Por qué se recomienda la inyección por constructor?
Permite campos final

Facilita testing

Evita nulls

Es la forma recomendada por Spring

Ejemplo real:

java
public MetricProducer(KafkaTemplate<String, Object> kafkaTemplate) {
    this.kafkaTemplate = kafkaTemplate;
}
❓ Diferencia entre @Component, @Service y @Configuration.
Anotación	Uso
@Component	Bean genérico
@Service	Lógica de negocio
@Configuration	Clase que define beans con @Bean
❓ ¿Qué es el ApplicationContext?
El contenedor de Spring que gestiona:

Beans

Dependencias

Ciclo de vida

AOP

Eventos

Es el “cerebro” de Spring.

🧩 BLOQUE 3 — Kafka
❓ ¿Cómo se garantiza el orden de los mensajes en Kafka?
El orden solo está garantizado dentro de una partición.

En tu proyecto:

Topic con 3 particiones

Listener con concurrency = 3

Cada hilo procesa una partición → orden garantizado por partición

❓ ¿Qué es un consumer group?
Conjunto de consumidores que cooperan para leer un topic.

Ejemplo real:

java
@KafkaListener(groupId = "metricsprocessor-group")
❓ ¿Cómo reconsumirías mensajes antiguos?
Cambiar el groupId

Resetear offsets con CLI

Usar seek() manualmente

❓ ¿Qué es una DLQ y cuándo la usarías?
Dead Letter Queue: topic donde van los mensajes que fallan tras varios retries.

Ejemplo real:

java
new NewTopic("metrics-events.DLT", 3, (short) 1)
Se usa cuando:

El mensaje está corrupto

La lógica no puede procesarlo

No quieres bloquear la partición

❓ ¿Cómo evitarías efectos secundarios si un mensaje se procesa dos veces?
✔ Idempotencia:

Guardar por event.id

Comprobar si ya se procesó

No repetir operaciones externas

❓ Diferencia entre at-least-once y exactly-once.
✔ At-least-once (lo que tienes ahora)
Puede procesarse más de una vez

Nunca se pierde un mensaje

✔ Exactly-once
Kafka Streams o transacciones

Mucho más complejo

❓ ¿Qué atributos clave tiene un topic?
Particiones

Factor de replicación

Retención

Cleanup policy

Min in-sync replicas

❓ ¿Qué es el offset?
El “puntero” que indica qué mensaje va después.

En tu listener:

Si haces ack.acknowledge() → Kafka avanza el offset

Si no → reentrega el mensaje