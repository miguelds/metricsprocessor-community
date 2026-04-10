# Ejemplo de estructura de un bounded context

mycontext/
├── api/
│   └── MyContextController.java
├── application/
│   └── MyContextService.java
├── domain/
│   ├── MyEntity.java
│   └── MyDomainService.java
├── infrastructure/
│   ├── persistence/
│   │   └── MyRepositoryImpl.java
│   └── kafka/
│       └── MyKafkaAdapter.java
└── config/
└── MyContextConfig.java

# Plantilla de controlador


```java
@RestController
@RequestMapping("/api/mycontext")
public class MyContextController {
private final MyContextService service;
}
```

# Plantilla de caso de uso

```java
@Service
public class MyContextService {
}
```

# Plantilla de entidad

```java
public class MyEntity {
}
```

# Plantilla de repositorio (puerto)

```java
public interface MyRepository {
}
```

# Plantilla de adaptador

```java
@Repository
public class MyRepositoryImpl implements MyRepository {
}
```