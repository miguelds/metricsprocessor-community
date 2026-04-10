package net.migueldiez.sensestack.metricsprocessor.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.EvaluationResult;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class ArchitectureTestRunner {

    public static void main(String[] args) throws Exception {
        String reportPath = "target/archunit-report.txt";
        Path path = Paths.get(reportPath);
        Files.createDirectories(path.getParent());

        JavaClasses classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_JARS)
                .importPackages("net.migueldiez.sensestack.metricsprocessor");

        List<ArchRule> rules = getAllRules();
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(reportPath))) {
            writer.println("====================================================");
            writer.println("ArchUnit Architecture Report");
            writer.println("====================================================");
            writer.println();

            int passed = 0;
            int failed = 0;

            for (ArchRule rule : rules) {
                writer.println("Rule: " + rule.getDescription());
                EvaluationResult result = rule.evaluate(classes);
                if (result.getFailureReport().isEmpty()) {
                    writer.println("Status: PASSED");
                    passed++;
                } else {
                    writer.println("Status: FAILED");
                    writer.println("Reason: " + result.getFailureReport().getDetails());
                    failed++;
                }
                writer.println("----------------------------------------------------");
            }

            writer.println();
            writer.println("Summary:");
            writer.println("Total Rules: " + rules.size());
            writer.println("Passed: " + passed);
            writer.println("Failed: " + failed);
        }
        
        System.out.println("ArchUnit report generated at: " + reportPath);
    }

    private static List<ArchRule> getAllRules() throws IllegalAccessException {
        List<ArchRule> rules = new ArrayList<>();
        Field[] fields = ArchitectureTest.class.getDeclaredFields();
        for (Field field : fields) {
            if (Modifier.isStatic(field.getModifiers()) && ArchRule.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                rules.add((ArchRule) field.get(null));
            }
        }
        return rules;
    }
}
