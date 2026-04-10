# Bloque 5 — REST vs gRPC

## Diferencias entre REST y gRPC

| Aspecto              | REST                                     | gRPC                                  |
|----------------------|------------------------------------------|---------------------------------------|
| **Protocolo**        | HTTP/1.1                                 | HTTP/2                                |
| **Formato de datos** | JSON (texto, más pesado)                 | Protobuf (binario, muy eficiente)     |
| **Modelo**           | Resource-based                           | RPC (Remote Procedure Call)           |
| **Performance**      | Más lento por parsing de JSON y overhead | Muy rápido: binario + multiplexación  |
| **Streaming**        | Limitado                                 | Streaming bidireccional nativo        |
| **Compatibilidad**   | Excelente para clientes web              | Requiere soporte de Protobuf + HTTP/2 |
| **Legibilidad**      | Fácil de leer y depurar                  | Menos legible (binario)               |

**Resumen:**  
REST es universal y simple.  
gRPC es rápido, eficiente y orientado a microservicios internos.

---

## ¿Cómo evitar *breaking changes* en una API?

Buenas prácticas generales:

- Versionar la API (v1, v2…).
- No eliminar campos; marcarlos como *deprecated*.
- Añadir campos nuevos sin modificar los existentes.
- No cambiar el significado de un campo.
- No cambiar tipos de datos ya publicados.
- En REST: mantener contratos JSON estables.
- En gRPC: no reutilizar tags numéricos de Protobuf.

---

## ¿Cómo marcar un campo como *deprecated* en Protobuf?

```proto
string email = 2 [deprecated = true];
El campo sigue existiendo, pero los clientes reciben un warning y se evita romper compatibilidad.

Ventajas de HTTP/2 en gRPC
Multiplexación: múltiples peticiones en una sola conexión sin bloqueo.

Compresión de cabeceras (HPACK): reduce tamaño y latencia.

Streaming bidireccional: cliente y servidor envían datos simultáneamente.

Conexiones persistentes: menos overhead.

Menor latencia: ideal para microservicios de alto rendimiento.

¿Qué es contract-first?
Enfoque donde:

Primero se define el contrato (Protobuf, OpenAPI, GraphQL schema…).

Después se genera el código del cliente y servidor a partir de ese contrato.

Ventajas:

Evita inconsistencias entre servicios.

Garantiza compatibilidad.

Facilita documentación.

Permite generar SDKs automáticamente.

En gRPC es el enfoque natural: primero escribes el .proto, luego generas el código.