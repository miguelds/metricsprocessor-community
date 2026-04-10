# 🧭 Playbook de Desarrollo en MetricsProcessor

Guía práctica para desarrollar en este proyecto sin romper la arquitectura.

---

## 1. Antes de empezar una tarea

- [ ] Identifica en qué **bounded context** encaja la funcionalidad:
    - `stations`, `analytics`, `ingestion`, `metrics`, `audit`, `shared`.
- [ ] Aclara si es:
    - cambio de dominio,
    - nuevo caso de uso,
    - nuevo endpoint,
    - cambio de infraestructura.

---

## 2. Dónde poner el código

- **Dominio nuevo** → `.../<bc>/domain/...`
- **Caso de uso nuevo** → `.../<bc>/application/...`
- **Endpoint REST/gRPC** → `.../<bc>/api/...`
- **JPA/Kafka/gRPC adapter** → `.../<bc>/infrastructure/...`
- **Tests** → `.../<bc>/test/{unit,integration,functional}`

---

## 3. Cómo implementar una nueva funcionalidad

1. **Modela el dominio**
    - Añade entidades / value objects / servicios de dominio.
2. **Define el caso de uso**
    - Crea un `Command` (`record`) si aplica.
    - Crea un servicio de aplicación que coordine el flujo.
3. **Conecta con infraestructura**
    - Implementa repositorios, adaptadores, endpoints.
4. **Añade tests**
    - Unitarios para dominio.
    - Integración para repositorios.
    - Funcionales para endpoints.

---

## 4. Cómo añadir un nuevo endpoint REST

1. Define el caso de uso en `application`.
2. Crea DTOs de entrada/salida si es necesario.
3. Crea un controlador en `api/`.
4. Llama al servicio de aplicación, no al dominio directamente.
5. Añade tests funcionales con MockMvc.

---

## 5. Cómo añadir un nuevo método de repositorio

1. Añade el método en la interfaz de `domain.repository`.
2. Implementa en `infrastructure.persistence`.
3. Añade test de integración con Testcontainers.

---

## 6. Cómo añadir un nuevo evento de dominio

1. Crea el evento en `domain.events`.
2. Emítelo desde `application` (no desde `domain`).
3. Publica el evento con `DomainEventPublisher`.
4. Añade tests para verificar que se publica.

---

## 7. Antes de abrir un PR

- [ ] Ejecutar `mvn test`.
- [ ] Pasar el checklist de PRs.
- [ ] Verificar que no se han roto límites de bounded contexts.
- [ ] Añadir/actualizar ADR si la decisión es relevante.
- [ ] Actualizar README si cambia algo visible.

---

## 8. Estilo de código

- Usar `record` para DTOs y comandos.
- Usar nombres expresivos.
- Evitar abreviaturas crípticas.
- Mantener métodos cortos y claros.

---

## 9. Comunicación

- Si una decisión afecta a varios bounded contexts → escribir un ADR.
- Si dudas dónde poner algo → priorizar claridad de dominio.

