# Etapa de construcción
FROM eclipse-temurin:21-jdk AS builder

# Instalar Maven
ENV MAVEN_VERSION=3.9.9
ENV MAVEN_HOME=/opt/maven
RUN apt-get update && apt-get install -y curl \
    && curl -fsSL https://archive.apache.org/dist/maven/maven-3/${MAVEN_VERSION}/binaries/apache-maven-${MAVEN_VERSION}-bin.tar.gz | tar xz -C /opt \
    && mv /opt/apache-maven-${MAVEN_VERSION} ${MAVEN_HOME} \
    && ln -s ${MAVEN_HOME}/bin/mvn /usr/bin/mvn \
    && rm -rf /var/lib/apt/lists/*

# Directorio de trabajo
WORKDIR /app

# Copiar archivos de configuración de Maven
COPY pom.xml ./
COPY mvnw ./
COPY .mvn ./.mvn

# Descargar dependencias (optimización de cache de Docker)
# Forzamos la descarga de plugins comunes también
RUN ./mvnw dependency:go-offline -B || true
RUN ./mvnw de.qaware.maven:go-offline-maven-plugin:1.2.8:resolve-dependencies -B || true

# Copiar el código fuente
COPY src ./src

# Compilar la aplicación
# Usamos el wrapper para consistencia
RUN ./mvnw clean package -DskipTests

# Etapa de ejecución
FROM eclipse-temurin:21-jdk

# Instalar Docker CLI (necesario para Testcontainers en docker-test)
RUN apt-get update && apt-get install -y ca-certificates curl gnupg \
    && install -m 0755 -d /etc/apt/keyrings \
    && curl -fsSL https://download.docker.com/linux/ubuntu/gpg | gpg --dearmor -o /etc/apt/keyrings/docker.gpg \
    && chmod a+r /etc/apt/keyrings/docker.gpg \
    && echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/ubuntu $(. /etc/os-release && echo "$VERSION_CODENAME") stable" > /etc/apt/sources.list.d/docker.list \
    && apt-get update && apt-get install -y docker-ce-cli \
    && rm -rf /var/lib/apt/lists/*

# Variables de entorno
ENV APP_ENV=dev
ENV APP_DEBUG=1
ENV JAVA_OPTS="-Xmx512m -Xms256m"

WORKDIR /app

# Copiar solo el JAR compilado desde la etapa de construcción
COPY --from=builder /app/target/*.jar app.jar
COPY --from=builder /app/mvnw ./
COPY --from=builder /app/.mvn ./.mvn
COPY --from=builder /app/pom.xml ./
COPY --from=builder /app/src ./src

# Exponer el puerto
EXPOSE 9094

# Comando de ejecución
CMD ["sh", "-c", "java ${JAVA_OPTS} -jar app.jar"]
