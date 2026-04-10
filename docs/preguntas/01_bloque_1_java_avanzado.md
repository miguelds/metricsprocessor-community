# 🧩 BLOQUE 1 — Java Avanzado, POO, Streams y Patrones

---

## 1. Principios básicos de la Programación Orientada a Objetos (POO)

### ✔ Encapsulación
Ocultar detalles internos y exponer solo lo necesario.

**Ejemplo del proyecto:**

```java
@Component
public class MetricProducer {
    private final KafkaTemplate<String, Object> kafkaTemplate;
}
```
kafkaTemplate es privado → nadie desde fuera puede modificarlo.

### ✔ Abstracción
Modelar conceptos del dominio sin exponer complejidad interna.

Ejemplo:

```java
public record MetricEvent(String id, double[] values, double result) {}
```
El evento representa un concepto del dominio sin exponer cómo se serializa o envía.

### ✔ Herencia
Reutilizar comportamiento entre clases.

Ejemplo:

```java
public class KafkaErrorHandler extends DefaultErrorHandler
```
Tu manejador de errores hereda de la implementación estándar de Spring Kafka.

### ✔ Polimorfismo
Un mismo método se comporta distinto según la implementación.

Ejemplo conceptual:

```java
interface MetricStrategy { double compute(double[] values); }
class AverageStrategy implements MetricStrategy { ... }
class MaxStrategy implements MetricStrategy { ... }
```

## 2. Patrón Singleton en Java puro
### ✔ Implementación correcta (thread-safe)
java
public class Singleton {
private static final Singleton INSTANCE = new Singleton();
private Singleton() {}
public static Singleton getInstance() { return INSTANCE; }
}
### ✔ En Spring no se usa manualmente
Los beans son singleton por defecto:

java
@Component
public class MetricProducer { ... }
## 3. Patrón Strategy

### ✔ Qué problema resuelve
Evitar if/else gigantes cuando hay múltiples formas de realizar una operación.

### ✔ Ejemplo aplicado al proyecto
java
interface MetricStrategy {
double compute(double[] values);
}

class AverageStrategy implements MetricStrategy { ... }
class MaxStrategy implements MetricStrategy { ... }
Inyección:

java
public class MetricService {
private final MetricStrategy strategy;
public MetricService(MetricStrategy strategy) { this.strategy = strategy; }
}


## 4. Diferencia entre Function y Predicate

Tipo	Firma	Devuelve	Uso
FunctionT,R>	R apply(T t)	un valor	transformar
Predicate	boolean test(T t)	true/false	filtrar

## 5. Agrupar una lista por atributo usando Streams

java
Map<String, List<User>> grouped =
users.stream().collect(Collectors.groupingBy(User::role));

## 6. Novedades relevantes de Java 17/21 respecto a Java 8
Records → usados en tu proyecto (MetricEvent)

Switch mejorado

Pattern matching

Sealed classes

Text blocks

Mejoras del GC (ZGC, G1)

