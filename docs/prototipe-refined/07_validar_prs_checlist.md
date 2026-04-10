# Checklist de Validación de PRs y Nuevos Desarrollos

Este checklist asegura que cada contribución mantiene la calidad, modularidad y coherencia del sistema.

---

## 🧱 1. Arquitectura y Bounded Contexts

- [ ] El código nuevo está ubicado en el **bounded context correcto**
- [ ] No hay dependencias cruzadas entre bounded contexts
- [ ] ArchUnit pasa sin violaciones
- [ ] No se introduce lógica de dominio en `application` o `infrastructure`
- [ ] No se introduce lógica de infraestructura en `domain`
- [ ] Los nombres de clases y paquetes reflejan el lenguaje del dominio

---

## 🧩 2. Dominio (DDD)

- [ ] Las entidades y value objects son **inmutables** cuando corresponde
- [ ] Los servicios de dominio no dependen de Spring ni de infraestructura
- [ ] Los agregados mantienen sus invariantes
- [ ] No hay getters/setters innecesarios
- [ ] Se usan value objects en lugar de tipos primitivos cuando aporta claridad

---

## 🚀 3. Casos de Uso (Application Layer)

- [ ] Los servicios de aplicación **solo coordinan**, no contienen lógica de negocio
- [ ] Las transacciones están correctamente definidas (`@Transactional`)
- [ ] Los comandos/DTOs son inmutables (`record`)
- [ ] No hay lógica duplicada entre casos de uso

---

## 🧱 4. Infraestructura (Hexagonal)

- [ ] Los adaptadores JPA no filtran detalles hacia el dominio
- [ ] Los repositorios implementan correctamente las interfaces del dominio
- [ ] Los endpoints REST no contienen lógica de negocio
- [ ] Los servicios gRPC están desacoplados del dominio
- [ ] Los eventos Kafka se publican desde application, no desde domain

---

## 🧪 5. Testing

- [ ] Hay tests unitarios para la lógica de dominio
- [ ] Hay tests de integración para repositorios JPA
- [ ] Hay tests funcionales para endpoints REST/gRPC
- [ ] Se usa Testcontainers para integración con PostgreSQL/Kafka
- [ ] Los tests están ubicados en:
  <bounded-context>/test/unit
  <bounded-context>/test/integration
  <bounded-context>/test/functional

Código
- [ ] Los tests no dependen entre sí
- [ ] Los tests no mockean el dominio (solo infraestructura)

---

## 🗄️ 6. Persistencia

- [ ] Las relaciones JPA están correctamente anotadas (LAZY/EAGER)
- [ ] No hay N+1 queries (validado con logs o EntityGraph)
- [ ] Las migraciones Flyway están versionadas y probadas
- [ ] No se modifican migraciones ya aplicadas (solo nuevas)

---

## 🔐 7. Seguridad

- [ ] Los endpoints sensibles están protegidos
- [ ] Se valida JWT correctamente
- [ ] No se exponen datos sensibles en logs
- [ ] No se filtran excepciones internas al cliente

---

## 🌐 8. API (REST/gRPC)

- [ ] Los endpoints REST siguen buenas prácticas (nombres, verbos, códigos HTTP)
- [ ] Los DTOs no exponen entidades JPA
- [ ] Los contratos gRPC están versionados en protobuf
- [ ] Los campos obsoletos están marcados como `deprecated`

---

## ⚙️ 9. Calidad del Código

- [ ] No hay warnings del compilador
- [ ] No hay código comentado
- [ ] No hay imports sin usar
- [ ] No hay duplicación de lógica
- [ ] Se sigue el estilo del proyecto (naming, estructura, patrones)

---

## 🚢 10. CI/CD

- [ ] El pipeline pasa: build + test + lint + security scan
- [ ] La imagen Docker se construye correctamente
- [ ] El despliegue en Kubernetes funciona en entorno de staging
- [ ] No se introducen dependencias que rompan el runtime

---

## 🧭 11. Documentación

- [ ] Se actualiza el README si cambia la arquitectura
- [ ] Se añade un ADR si la decisión es relevante
- [ ] Se documentan endpoints nuevos (REST/gRPC)
- [ ] Se documentan migraciones Flyway

---

# ✔ Resultado esperado

Si todo lo anterior se cumple:

- el PR es seguro,
- el sistema sigue siendo modular,
- la arquitectura se mantiene limpia,
- y el onboarding de nuevos desarrolladores sigue siendo rápido.