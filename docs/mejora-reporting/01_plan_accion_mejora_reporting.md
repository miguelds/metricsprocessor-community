
# 🧭 Plan de Mejora de la Capa de Reporting Técnico (Arquitectura + Calidad)

Este documento define cómo mejorar el portal de reporting técnico del proyecto `metricsprocessor`, añadiendo informes de cobertura, dependencias, arquitectura y calidad del código.

---

# 📌 1. Añadir informe JaCoCo (HTML)

## ✔ 1.1. Activar JaCoCo en Maven

En `pom.xml`:

```xml
<build>
  <plugins>
    <plugin>
      <groupId>org.jacoco</groupId>
      <artifactId>jacoco-maven-plugin</artifactId>
      <version>0.8.12</version>
      <executions>
        <execution>
          <goals>
            <goal>prepare-agent</goal>
          </goals>
        </execution>
        <execution>
          <id>report</id>
          <phase>verify</phase>
          <goals>
            <goal>report</goal>
          </goals>
        </execution>
      </executions>
    </plugin>
  </plugins>
</build>
✔ 1.2. Generar informe
Código
mvn clean verify
El informe se genera en:

Código
target/site/jacoco/index.html
✔ 1.3. Añadir enlace al portal doc/index.html
html
<li><a href="../target/site/jacoco/index.html">JaCoCo Coverage Report</a></li>
📌 2. Añadir informe de dependencias entre paquetes
Queremos un informe visual de:

dependencias entre módulos

ciclos

acoplamientos

paquetes que violan arquitectura

✔ 2.1. Añadir plugin Maven jdeps-maven-plugin
xml
<plugin>
  <groupId>com.github.siom79.jdeps</groupId>
  <artifactId>jdeps-maven-plugin</artifactId>
  <version>0.1.0</version>
  <executions>
    <execution>
      <goals>
        <goal>jdeps</goal>
      </goals>
      <phase>verify</phase>
    </execution>
  </executions>
</plugin>
✔ 2.2. Generar informe
Código
mvn verify
El informe aparece en:

Código
target/jdeps-report.html
✔ 2.3. Añadir enlace al portal
html
<li><a href="../target/jdeps-report.html">JDeps Dependency Report</a></li>
📌 3. Añadir informe de arquitectura (ArchUnit)
ArchUnit no genera HTML por defecto, pero podemos:

generar un informe de texto

guardarlo en target/archunit-report.txt

enlazarlo desde el portal

✔ 3.1. Añadir plugin Maven para ejecutar ArchUnit como fase
xml
<plugin>
  <groupId>org.codehaus.mojo</groupId>
  <artifactId>exec-maven-plugin</artifactId>
  <version>3.1.0</version>
  <executions>
    <execution>
      <id>run-archunit</id>
      <phase>verify</phase>
      <goals>
        <goal>java</goal>
      </goals>
      <configuration>
        <mainClass>net.migueldiez.sensestack.metricsprocessor.architecture.ArchitectureTestRunner</mainClass>
      </configuration>
    </execution>
  </executions>
</plugin>
✔ 3.2. Crear runner ArchUnit
📁 src/test/java/.../ArchitectureTestRunner.java

java
public class ArchitectureTestRunner {
    public static void main(String[] args) throws Exception {
        ArchitectureTest test = new ArchitectureTest();
        test.runAllRulesAndWriteReport("target/archunit-report.txt");
    }
}
✔ 3.3. Añadir enlace al portal
html
<li><a href="../target/archunit-report.txt">ArchUnit Architecture Report</a></li>
📌 4. Añadir análisis de calidad del código
✔ 4.1. Activar SpotBugs
xml
<plugin>
  <groupId>com.github.spotbugs</groupId>
  <artifactId>spotbugs-maven-plugin</artifactId>
  <version>4.8.3.0</version>
  <executions>
    <execution>
      <phase>verify</phase>
      <goals>
        <goal>spotbugs</goal>
      </goals>
    </execution>
  </executions>
</plugin>
Informe:

Código
target/site/spotbugs.html
Enlace:

html
<li><a href="../target/site/spotbugs.html">SpotBugs Report</a></li>
📌 5. Añadir análisis de estilo (Checkstyle)
xml
<plugin>
  <groupId>org.apache.maven.plugins</groupId>
  <artifactId>maven-checkstyle-plugin</artifactId>
  <version>3.3.1</version>
  <executions>
    <execution>
      <phase>verify</phase>
      <goals>
        <goal>checkstyle</goal>
      </goals>
    </execution>
  </executions>
</plugin>
Informe:

Código
target/site/checkstyle.html
Enlace:

html
<li><a href="../target/site/checkstyle.html">Checkstyle Report</a></li>
📌 6. Añadir análisis de duplicación (CPD)
xml
<plugin>
  <groupId>org.apache.maven.plugins</groupId>
  <artifactId>maven-pmd-plugin</artifactId>
  <version>3.21.0</version>
  <executions>
    <execution>
      <phase>verify</phase>
      <goals>
        <goal>cpd-check</goal>
      </goals>
    </execution>
  </executions>
</plugin>
Informe:

Código
target/site/cpd.html
Enlace:

html
<li><a href="../target/site/cpd.html">CPD Duplication Report</a></li>
📌 7. Actualizar doc/index.html
Ejemplo:

html
<h2>Architecture & Quality Reports</h2>
<ul>
  <li><a href="../target/site/jacoco/index.html">JaCoCo Coverage Report</a></li>
  <li><a href="../target/jdeps-report.html">JDeps Dependency Report</a></li>
  <li><a href="../target/archunit-report.txt">ArchUnit Architecture Report</a></li>
  <li><a href="../target/site/spotbugs.html">SpotBugs Report</a></li>
  <li><a href="../target/site/checkstyle.html">Checkstyle Report</a></li>
  <li><a href="../target/site/cpd.html">CPD Duplication Report</a></li>
</ul>
🏁 Resultado final
Tras aplicar este plan, tu portal doc/index.html se convierte en un dashboard de arquitectura profesional, con:

✔ Cobertura de tests (JaCoCo)

✔ Dependencias entre paquetes (JDeps)

✔ Informe de arquitectura (ArchUnit)

✔ Análisis estático (SpotBugs)

✔ Estilo de código (Checkstyle)

✔ Duplicación (CPD)

✔ Acceso directo a Keycloak, Kafka UI, Swagger

Un arquitecto que abra ese portal verá todo lo que necesita para evaluar la salud del sistema.