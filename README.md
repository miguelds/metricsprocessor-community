# MetricsProcessor — Community Edition

> **Proyecto de I+D open source** para aprender y practicar arquitectura de software moderna con Java 21, Spring Boot y Apache Kafka.
> Diseñado con **DDD + Arquitectura Hexagonal + Package by Component**.

---

## 🎯 ¿Qué es esto?

Este repositorio es un **backend real y funcional** que construí como proyecto de aprendizaje para profundizar en conceptos avanzados de Java y Spring Boot. Lo comparto como recurso libre para que cualquiera pueda estudiarlo, ejecutarlo y usarlo como referencia.

**Ideal si quieres aprender / repasar:**
- Domain-Driven Design (DDD) aplicado en un proyecto real
- Arquitectura Hexagonal con Spring Boot
- Integración con Apache Kafka (producer + consumer + DLQ)
- Seguridad con Keycloak + OAuth2 / JWT
- PostgreSQL + Flyway para migraciones de esquema
- Testing con Testcontainers, JUnit 5 y Mockito
- API REST documentada con OpenAPI / Swagger
- Streaming reactivo con SSE (Server-Sent Events)
- Contenerización completa con Docker + docker-compose

---

## 📦 Stack tecnológico

| Capa | Tecnología |
|------|-----------|
| Lenguaje | Java 21 (records, sealed classes, pattern matching) |
| Framework | Spring Boot 3.3.5 |
| Mensajería | Apache Kafka + Zookeeper |
| Persistencia | PostgreSQL 14 + Spring Data JPA + Flyway |
| Seguridad | Keycloak 24 + Spring Security OAuth2 Resource Server |
| Tests | JUnit 5 + Mockito + Testcontainers |
| API Docs | SpringDoc OpenAPI 3 / Swagger UI |
| Build | Maven 3.9.9 + Docker + Makefile |

---

## 📚 Documentación incluida

En la carpeta [`docs/`](./docs) encontrarás documentación real del proceso de construcción:

- **`docs/arquitectura/`** — Diseño DDD, Hexagonal y diagramas C4 (nivel 1 y 2)
- **`docs/preguntas/`** — +200 preguntas y respuestas de entrevista técnica (Java avanzado, Spring Boot, Kafka, seguridad, testing, arquitectura)
- **`docs/prototipe-refined/`** — ADRs, playbooks, anti-patrones, cómo defender la arquitectura
- **`docs/refactor/`** — Proceso de refactoring hacia package-by-component
- **`docs/programacion-reactiva/`** — Introducción a programación reactiva
- **`docs/evaluation-architecture/`** — Evaluación crítica de la arquitectura

---

## 🖥️ Entorno recomendado: Linux

> Este proyecto funciona mejor en **Linux**. Si usas Windows o macOS, la forma más sencilla de tener un entorno idéntico es levantar una máquina virtual con **Kubuntu** usando VirtualBox.

### Paso 1 — Instalar VirtualBox + Kubuntu

1. Descarga **VirtualBox** desde [virtualbox.org](https://www.virtualbox.org/wiki/Downloads) e instálalo en tu sistema operativo host.
2. Descarga la ISO de **Kubuntu 24.04 LTS** desde [kubuntu.org/download](https://kubuntu.org/download/).
3. Crea una nueva VM en VirtualBox:
   - **RAM**: mínimo 8 GB recomendado (Kafka + Postgres + la app consumen memoria)
   - **Disco**: mínimo 40 GB
   - **CPU**: 2-4 cores
4. Arranca la VM con la ISO y sigue el instalador de Kubuntu.

---

### Paso 2 — Instalar SDKMAN + Java 21 + Maven

[SDKMAN](https://sdkman.io/) es el gestor de versiones de Java más cómodo para desarrollo. Permite tener múltiples versiones de Java y Maven y cambiar entre ellas con un solo comando.

```bash
# Instalar SDKMAN
curl -s "https://get.sdkman.io" | bash
source "$HOME/.sdkman/bin/sdkman-init.sh"

# Instalar Java 21 (Temurin)
sdk install java 21.0.3-tem

# Instalar Maven
sdk install maven 3.9.9

# Verificar
java -version
mvn -version
```

---

### Paso 3 — Instalar Docker Engine

Sigue la guía oficial para Debian/Ubuntu: [docs.docker.com/engine/install/debian](https://docs.docker.com/engine/install/debian/)

```bash
# Eliminar versiones antiguas si las hubiera
sudo apt-get remove docker docker-engine docker.io containerd runc

# Instalar dependencias
sudo apt-get update
sudo apt-get install -y ca-certificates curl gnupg

# Añadir la clave GPG oficial de Docker
sudo install -m 0755 -d /etc/apt/keyrings
curl -fsSL https://download.docker.com/linux/ubuntu/gpg | \
  sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg
sudo chmod a+r /etc/apt/keyrings/docker.gpg

# Añadir el repositorio
echo \
  "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] \
  https://download.docker.com/linux/ubuntu \
  $(. /etc/os-release && echo "$VERSION_CODENAME") stable" | \
  sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

# Instalar Docker Engine + Compose plugin
sudo apt-get update
sudo apt-get install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin

# Añadir tu usuario al grupo docker (sin necesidad de sudo)
sudo usermod -aG docker $USER
newgrp docker

# Verificar
docker --version
docker compose version
```

> ⚠️ **Nota**: Este proyecto usa `docker-compose` (v1 standalone). Si tu instalación solo tiene el plugin `docker compose` (v2), puedes usarlo igualmente — simplemente sustituye `docker-compose` por `docker compose` en los comandos.

---

### Paso 4 — Instalar IntelliJ IDEA Community

IntelliJ IDEA Community Edition es gratuita y más que suficiente para trabajar con este proyecto.

```bash
# Con SDKMAN (forma más sencilla)
sdk install idea

# O descarga el .tar.gz desde:
# https://www.jetbrains.com/idea/download/?section=linux
# y extrae en /opt:
# sudo tar -xzf ideaIC-*.tar.gz -C /opt/
# /opt/idea-IC-*/bin/idea.sh
```

**Plugins recomendados** (instálalos desde `Settings > Plugins`):
- **Lombok** — necesario para las anotaciones del proyecto
- **SonarLint** — análisis de calidad en tiempo real
- **Docker** — gestión de contenedores desde el IDE
- **Kafka** — visualización de topics desde el IDE (opcional)

---

### Paso 5 — Clonar y arrancar

```bash
git clone https://github.com/miguelds/metricsprocessor-community.git
cd metricsprocessor-community

# Levantar toda la infraestructura
docker-compose up -d

# Ejecutar la aplicación
./mvnw spring-boot:run
```

Abre http://localhost:9094/swagger-ui.html y ya tienes la API disponible. 🎉

---

## 🚀 Quickstart

Servicio de procesamiento de métricas basado en Spring Boot y Apache Kafka.

## Tecnologías

- **Java**: OpenJDK 21
- **Framework**: Spring Boot 3.3.5
- **Messaging**: Apache Kafka
- **Build**: Maven 3.9.9

## Requisitos

- Docker y Docker Compose
- O bien: Java 21 + Maven 3.9+

## Ejecución con Docker

### 1. Construir y ejecutar todos los servicios

```bash
docker-compose up -d
```

Este comando levantará:
- **Zookeeper** en el puerto `2181`
- **Kafka** en el puerto `9092`
- **Kafka UI** en el puerto `8081` (http://localhost:8081)
- **Metrics Processor** en el puerto `9094`

### 2. Ver logs del servicio

```bash
docker-compose logs -f metrics-processor
```

### 3. Reconstruir la imagen después de cambios

```bash
docker-compose up -d --build metrics-processor
```

### 4. Detener todos los servicios

```bash
docker-compose down
```

### 5. Detener y eliminar volúmenes

```bash
docker-compose down -v
```

## Ejecución local (sin Docker)

### 1. Iniciar Kafka localmente o usar Docker

```bash
docker-compose up -d zookeeper kafka kafka-ui
```

### 2. Ejecutar la aplicación

```bash
./mvnw spring-boot:run
```

O compilar y ejecutar:

```bash
./mvnw clean package
java -jar target/metricsprocessor-0.0.1-SNAPSHOT.jar
```

## Configuración y Perfiles

La aplicación soporta diferentes perfiles de configuración según el entorno de ejecución:

| Perfil | Descripción | Uso |
|--------|-------------|-----|
| `dev` | Configuración para desarrollo local. Usa `localhost` para los servicios. | Activado por defecto. |
| `docker` | Configuración para ejecución dentro de contenedores Docker. Usa nombres de servicio de Docker. | Se activa automáticamente en `docker-compose`. |
| `test` | Configuración para tests unitarios y de integración. Usa base de datos en memoria (H2). | Se activa automáticamente al ejecutar tests. |
| `test-docker` | Permite ejecutar tests contra la infraestructura levantada en Docker Compose. | `./mvnw test -Dspring.profiles.active=test-docker` |

### Variables de Entorno

- `SPRING_PROFILES_ACTIVE`: Perfil de Spring activo (ej: `dev`, `docker`).
- `SPRING_KAFKA_BOOTSTRAP_SERVERS`: Servidores Kafka (ej: `kafka:9092` o `localhost:9092`).
- `JAVA_OPTS`: Opciones JVM (default: `-Xmx512m -Xms256m`).
- `APP_ENV`: Entorno de la aplicación (ej: `dev`, `docker`).
- `APP_DEBUG`: Modo debug (default: `1`).

## Endpoints

- **Aplicación**: http://localhost:9094
- **Kafka UI**: http://localhost:8081
- **Swagger UI**: http://localhost:9094/swagger-ui.html (si está habilitado)

## Desarrollo

### Ejecutar tests

Localmente (usa H2 y Kafka mock/local):
```bash
./mvnw test
```

O usando el Makefile:
```bash
make local-test
```

En el contenedor Docker (usa infraestructura real de Docker):
```bash
make docker-test
```

### Reporte de cobertura (Jacoco)

```bash
./mvnw clean test jacoco:report
```

El reporte estará disponible en: `target/site/jacoco/index.html`

## Estructura del Proyecto

```
metricsprocessor/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── net/migueldiez/sensestack/metricsprocessor/
│   │   └── resources/
│   │       └── application.yaml
│   └── test/
├── Dockerfile
├── docker-compose.yml
├── pom.xml
└── README.md
```

## Licencia

[Especificar licencia]

