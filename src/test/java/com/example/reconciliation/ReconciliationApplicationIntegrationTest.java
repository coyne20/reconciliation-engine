package com.example.reconciliation;

import com.example.reconciliation.engine.ReconciliationEngine;
import com.example.reconciliation.service.CsvReaderService;
import com.example.reconciliation.service.ReconciliationService;
import com.example.reconciliation.service.ReportGeneratorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test that manually wires dependencies instead of using Spring Boot context
 * to avoid System.exit() calls from CommandLineRunner
 */
class ReconciliationApplicationIntegrationTest {

    @TempDir
    Path tempDir;

    private ReconciliationEngine reconciliationEngine;

    @BeforeEach
    void setUp() {
        // Manual dependency injection without Spring Boot
        CsvReaderService csvReaderService = new CsvReaderService();
        ReconciliationService reconciliationService = new ReconciliationService();
        ReportGeneratorService reportGeneratorService = new ReportGeneratorService();

        reconciliationEngine = new ReconciliationEngine();

        // Inject dependencies using reflection
        try {
            setField(reconciliationEngine, "csvReaderService", csvReaderService);
            setField(reconciliationEngine, "reconciliationService", reconciliationService);
            setField(reconciliationEngine, "reportGeneratorService", reportGeneratorService);
        } catch (Exception e) {
            throw new RuntimeException("Failed to setup test dependencies", e);
        }
    }

    private void setField(Object target, String fieldName, Object value) throws Exception {
        java.lang.reflect.Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    void testFullReconciliationWorkflow() throws Exception {
        // Create test CSV files
        String file1Content = "id,amount,date\n" +
                "ID001,100.50,2023-01-15\n" +
                "ID002,200.75,2023-02-20\n" +
                "ID003,150.25,2023-03-10\n" +
                "ID001,50.25,2023-01-15\n";  // Duplicate ID for aggregation

        String file2Content = "id,amount,date\n" +
                "ID001,150.75,2023-01-15\n" +  // Same total as file1 after aggregation
                "ID002,180.75,2023-02-20\n" +  // Different amount
                "ID004,300.00,2023-04-05\n";   // Only in file2

        Path file1 = tempDir.resolve("file1.csv");
        Path file2 = tempDir.resolve("file2.csv");
        Path outputDir = tempDir.resolve("output");

        Files.write(file1, file1Content.getBytes());
        Files.write(file2, file2Content.getBytes());
        Files.createDirectories(outputDir);

        // Execute reconciliation using the engine directly (not Spring Boot main)
        assertDoesNotThrow(() -> {
            reconciliationEngine.executeReconciliation(
                    file1.toString(),
                    file2.toString(),
                    outputDir.toString()
            );
        });

        // Verify output files were created
        List<Path> outputFiles = Files.list(outputDir)
                .filter(Files::isRegularFile)
                .collect(java.util.stream.Collectors.toList());

        assertTrue(outputFiles.stream().anyMatch(p -> p.getFileName().toString().startsWith("matched_records_")),
                "Matched records file not found");
        assertTrue(outputFiles.stream().anyMatch(p -> p.getFileName().toString().startsWith("unmatched_records_")),
                "Unmatched records file not found");
        assertTrue(outputFiles.stream().anyMatch(p -> p.getFileName().toString().equals("reconciliation_execution_log.txt")),
                "Execution log file not found");

        // Verify matched records file content
        Path matchedFile = outputFiles.stream()
                .filter(p -> p.getFileName().toString().startsWith("matched_records_"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Matched records file not found"));

        List<String> matchedLines = Files.readAllLines(matchedFile);
        assertTrue(matchedLines.size() >= 2, "Expected header plus data rows"); // Header + at least 1 match

        String matchedContent = String.join("\n", matchedLines);
        assertTrue(matchedContent.contains("ID001"), "ID001 should be matched after aggregation");
        assertTrue(matchedContent.contains("ID002"), "ID002 should be matched despite different amounts");

        // Verify unmatched records file content
        Path unmatchedFile = outputFiles.stream()
                .filter(p -> p.getFileName().toString().startsWith("unmatched_records_"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Unmatched records file not found"));

        List<String> unmatchedLines = Files.readAllLines(unmatchedFile);
        String unmatchedContent = String.join("\n", unmatchedLines);
        assertTrue(unmatchedContent.contains("ID003"), "ID003 should be unmatched (only in file1)");
        assertTrue(unmatchedContent.contains("ID004"), "ID004 should be unmatched (only in file2)");

        // Verify execution log
        Path logFile = outputDir.resolve("reconciliation_execution_log.txt");
        assertTrue(Files.exists(logFile), "Execution log should exist");
        String logContent = Files.readString(logFile);
        assertTrue(logContent.contains("Matched Records: 2"), "Should have 2 matched records");
        assertTrue(logContent.contains("Unmatched Records: 2"), "Should have 2 unmatched records");
    }

    @Test
    void testReconciliationWithEmptyFiles() throws Exception {
        String emptyContent = "id,amount,date\n";

        Path file1 = tempDir.resolve("empty1.csv");
        Path file2 = tempDir.resolve("empty2.csv");
        Path outputDir = tempDir.resolve("output");

        Files.write(file1, emptyContent.getBytes());
        Files.write(file2, emptyContent.getBytes());
        Files.createDirectories(outputDir);

        assertDoesNotThrow(() -> {
            reconciliationEngine.executeReconciliation(
                    file1.toString(),
                    file2.toString(),
                    outputDir.toString()
            );
        });

        // Verify execution log shows zero records
        Path logFile = outputDir.resolve("reconciliation_execution_log.txt");
        String logContent = Files.readString(logFile);
        assertTrue(logContent.contains("Matched Records: 0"));
        assertTrue(logContent.contains("Unmatched Records: 0"));
    }
}