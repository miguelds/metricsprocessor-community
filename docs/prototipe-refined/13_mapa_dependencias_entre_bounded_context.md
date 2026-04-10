# 🗺️ Mapa de dependencias entre Bounded Contexts

Este documento describe **qué bounded context puede depender de cuál**.

---

## Bounded Contexts

- `stations`
- `analytics`
- `ingestion`
- `metrics`
- `audit`
- `shared`

---

## Reglas de dependencia permitidas

- `stations` → puede depender de `shared`
- `analytics` → puede depender de `stations`, `shared`
- `ingestion` → puede depender de `analytics` (casos de uso), `shared`
- `metrics` → puede depender de `analytics`, `stations`, `shared`
- `audit` → puede depender de `shared`
- `shared` → no depende de ningún bounded context

---

## Grafo de dependencias (direccional)

- `shared`  
  ↳ base común (errores, seguridad, config)

- `stations` → `shared`

- `analytics` → `stations`, `shared`

- `ingestion` → `analytics`, `shared`

- `metrics` → `analytics`, `stations`, `shared`

- `audit` → `shared`

---

## Reglas explícitas

- ❌ `stations` NO puede depender de `analytics`, `ingestion`, `metrics`, `audit`.
- ❌ `analytics` NO puede depender de `ingestion`, `metrics`, `audit`.
- ❌ `ingestion` NO puede depender de `metrics`, `audit`, `stations` directamente (solo a través de `analytics` si aplica).
- ❌ `metrics` NO puede depender de `ingestion` ni de `audit`.
- ❌ `audit` NO puede depender de `stations`, `analytics`, `ingestion`, `metrics`.

Estas reglas deben validarse con **ArchUnit**.

