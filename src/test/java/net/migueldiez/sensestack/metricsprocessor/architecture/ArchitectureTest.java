package net.migueldiez.sensestack.metricsprocessor.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(
        packages = "net.migueldiez.sensestack.metricsprocessor",
        importOptions = {
                ImportOption.DoNotIncludeTests.class,
                ImportOption.DoNotIncludeJars.class
        }
)
public class ArchitectureTest {

    // ============================
    // 1. REGLAS DE CAPAS HEXAGONALES
    // ============================

    @ArchTest
    static final ArchRule domain_should_not_depend_on_infrastructure =
            noClasses()
                    .that().resideInAPackage("..domain..")
                    .should().dependOnClassesThat().resideInAPackage("..infrastructure..")
                    .because("El dominio debe ser puro y no depender de infraestructura");


    @ArchTest
    static final ArchRule application_should_not_depend_on_api =
            noClasses()
                    .that().resideInAPackage("..application..")
                    .should().dependOnClassesThat().resideInAPackage("..api..")
                    .because("La capa de aplicación no debe depender de controladores REST");


    // ============================
    // 2. REGLAS DE BOUNDED CONTEXTS
    // ============================

    @ArchTest
    static final ArchRule metrics_should_not_depend_on_audit =
            noClasses()
                    .that().resideInAPackage("..metrics..")
                    .should().dependOnClassesThat().resideInAPackage("..audit..")
                    .because("Metrics y Audit son bounded contexts independientes");


    @ArchTest
    static final ArchRule ingestion_should_not_depend_on_metrics =
            noClasses()
                    .that().resideInAPackage("..ingestion..")
                    .should().dependOnClassesThat().resideInAPackage("..metrics..")
                    .because("Ingestion no debe depender de Metrics");


    @ArchTest
    static final ArchRule analytics_should_not_depend_on_stations =
            noClasses()
                    .that().resideInAPackage("..analytics..")
                    .should().dependOnClassesThat().resideInAPackage("..stations..")
                    .because("Analytics y Stations deben estar desacoplados");


    // ============================
    // 3. REGLAS DE SHARED
    // ============================

    @ArchTest
    static final ArchRule shared_should_not_depend_on_feature_modules =
            noClasses()
                    .that().resideInAPackage("..shared..")
                    .should().dependOnClassesThat()
                    .resideInAnyPackage("..metrics..", "..audit..", "..ingestion..", "..stations..", "..analytics..")
                    .because("El módulo shared debe ser estable y no depender de módulos funcionales");
}
