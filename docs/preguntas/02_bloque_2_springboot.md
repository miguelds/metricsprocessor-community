# 🧩 BLOQUE 2 — Spring Boot Profundo

## 1. ¿Cómo se define un bean en Spring?
✔ Por anotación
java
@Component
@Service
@Repository
Ejemplo real:

java
@Component
public class MetricConsumer { ... }
✔ Por configuración
java
@Configuration
public class KafkaTopicConfig {
@Bean
public NewTopic metricsTopic() { ... }
}
## 2. Diferencia entre @Primary y @Qualifier
@Primary → bean por defecto cuando hay varios candidatos.

@Qualifier → seleccionar explícitamente un bean.

## 3. ¿Para qué sirven los profiles?
Permiten activar beans/configuración según el entorno (dev, prod, test).

java
@Profile("dev")
@Bean
public DataSource devDataSource() { ... }
## 4. Condicionar la creación de un bean a una propiedad
java
@ConditionalOnProperty(name = "metrics.enabled", havingValue = "true")
@Bean
public MetricService metricService() { ... }
## 5. ¿Por qué se recomienda la inyección por constructor?
Permite campos final

Facilita testing

Evita nulls

Es la forma recomendada por Spring

Ejemplo real:

java
public MetricProducer(KafkaTemplate<String, Object> kafkaTemplate) {
this.kafkaTemplate = kafkaTemplate;
}
## 6. Diferencia entre @Component, @Service y @Configuration
Anotación	Uso
@Component	Bean genérico
@Service	Lógica de negocio
@Configuration	Clase que define beans con @Bean
## 7. ¿Qué es el ApplicationContext?
El contenedor de Spring que gestiona:

Creación de beans

Inyección de dependencias

Ciclo de vida

AOP

Eventos

Es el “cerebro” de Spring.

