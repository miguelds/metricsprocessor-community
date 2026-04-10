# 🔐 BLOQUE 4 — Seguridad / IAM (Preguntas y Respuestas)

Este documento recoge las preguntas típicas de entrevista relacionadas con **seguridad**, **OAuth2**, **JWT**, **Keycloak** y **Spring Security**, con respuestas claras y aplicadas al proyecto.

---

# 1. Diferencia entre autenticación y autorización

### ✔ Autenticación
Proceso de **verificar quién eres**.  
Ejemplo: validar usuario/contraseña, validar un token JWT.

### ✔ Autorización
Proceso de **verificar qué puedes hacer**.  
Ejemplo: comprobar si un usuario tiene el rol `ADMIN` para acceder a un endpoint.

> “Primero demuestras quién eres (autenticación), luego qué puedes hacer (autorización).”

---

# 2. ¿Cómo funciona OAuth2?

OAuth2 es un **protocolo de delegación de acceso**.  
Permite que un cliente obtenga permisos para acceder a recursos protegidos sin compartir credenciales.

### Actores:
- **Resource Owner** → el usuario
- **Client** → la app que quiere acceder
- **Authorization Server** → emite tokens (Keycloak)
- **Resource Server** → API protegida (tu microservicio)

### Flujo general:
1. El cliente pide permiso al usuario.
2. El Authorization Server autentica al usuario.
3. El Authorization Server emite un **Access Token**.
4. El cliente usa ese token para llamar a la API.
5. La API valida el token y responde.

---

# 3. ¿Qué es un JWT y qué contiene?

JWT = **JSON Web Token**, un token firmado que contiene información del usuario.

### Estructura:
header.payload.signature

Código

### Contenido típico:
- `sub` → ID del usuario
- `exp` → fecha de expiración
- `iat` → fecha de emisión
- `iss` → quién lo emitió
- `roles` → roles del usuario

### Ventajas:
- No requiere sesión en servidor
- Autocontenido
- Rápido de validar

---

# 4. ¿Has trabajado con Keycloak? ¿Cómo se configura un realm y un client?

### ✔ Realm
Un “espacio de seguridad” aislado.  
Pasos:
1. Crear un realm
2. Crear usuarios
3. Crear roles
4. Crear grupos

### ✔ Client
Una aplicación que usará OAuth2.  
Pasos:
1. Crear un client
2. Configurar redirect URIs
3. Configurar tipo de acceso (confidential/public)
4. Configurar mappers para incluir roles en el token

---

# 5. ¿Cómo se valida un token en Spring Boot?

Usando Spring Security + Resource Server:

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/metrics/**").authenticated()
                .anyRequest().permitAll()
            )
            .oauth2ResourceServer(oauth -> oauth.jwt());

        return http.build();
    }
}
Spring:

Descarga las claves públicas del Authorization Server

Valida la firma del JWT

Extrae roles y claims

6. ¿Qué es un interceptor de seguridad?
Un componente que intercepta peticiones antes de llegar al controlador.

En Spring Security:

Los filtros (OncePerRequestFilter) interceptan peticiones

Validan tokens

Añaden información al contexto de seguridad

7. ¿Qué es el flujo Client Credentials?
Flujo OAuth2 sin usuario, usado para comunicación entre microservicios.

Características:
No hay login

El cliente se autentica con client_id + client_secret

El token representa al servicio, no a un usuario

Ejemplo:
Un microservicio llama a otro para procesar métricas.