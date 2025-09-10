package com.example.reconciliation.service;

import com.example.reconciliation.model.AggregatedRecord;
import com.example.reconciliation.model.ReconciliationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class ReportGeneratorServiceTest {

    @TempDir
    Path tempDir;

    private ReportGeneratorService reportGeneratorService;
    private ReconciliationResult testResult;

    @BeforeEach
    void setUp() {
        reportGeneratorService = new ReportGeneratorService();
        testResult = createTestReconciliationResult();
    }

    private ReconciliationResult createTestReconciliationResult() {
        List<ReconciliationResult.MatchedRecord> matchedRecords = new ArrayList<>();
        List<AggregatedRecord> unmatchedRecords = new ArrayList<>();

        // Create matched records
        AggregatedRecord file1Record1 = new AggregatedRecord("ID001", new BigDecimal("100.50"), LocalDate.of(2023, 1, 15), "FILE1");
        AggregatedRecord file2Record1 = new AggregatedRecord("ID001", new BigDecimal("100.50"), LocalDate.of(2023, 1, 15), "FILE2");
        matchedRecords.add(new ReconciliationResult.MatchedRecord("ID001", file1Record1, file2Record1));

        AggregatedRecord file1Record2 = new AggregatedRecord("ID002", new BigDecimal("200.75"), LocalDate.of(2023, 2, 20), "FILE1");
        AggregatedRecord file2Record2 = new AggregatedRecord("ID002", new BigDecimal("190.75"), LocalDate.of(2023, 2, 20), "FILE2");
        matchedRecords.add(new ReconciliationResult.MatchedRecord("ID002", file1Record2, file2Record2));

        // Create unmatched records
        unmatchedRecords.add(new AggregatedRecord("ID003", new BigDecimal("300.25"), LocalDate.of(2023, 3, 10), "FILE1"));
        unmatchedRecords.add(new AggregatedRecord("ID004", new BigDecimal("400.00"), LocalDate.of(2023, 4, 5), "FILE2"));

        return new ReconciliationResult(matchedRecords, unmatchedRecords, LocalDateTime.of(2023, 5, 15, 14, 30, 45));
    }

    @Test
    void testGenerateReports() throws IOException {
        reportGeneratorService.generateReports(testResult, tempDir.toString());

        // Check that all expected files were created
        assertTrue(Files.exists(tempDir.resolve("matched_records_20230515_143045.csv")));
        assertTrue(Files.exists(tempDir.resolve("unmatched_records_20230515_143045.csv")));
        assertTrue(Files.exists(tempDir.resolve("reconciliation_execution_log.txt")));
    }

    @Test
    void testMatchedRecordsReportContent() throws IOException {
        reportGeneratorService.generateReports(testResult, tempDir.toString());

        Path matchedFile = tempDir.resolve("matched_records_20230515_143045.csv");
        List<String> lines = Files.readAllLines(matchedFile);

        // Check header
        assertEquals("\"id\",\"file1_amount\",\"file1_date\",\"file2_amount\",\"file2_date\",\"amount_difference\"", lines.get(0));

        // Check data rows
        assertEquals(3, lines.size()); // Header + 2 data rows

        assertTrue(lines.get(1).contains("ID001"));
        assertTrue(lines.get(1).contains("100.50"));
        assertTrue(lines.get(1).contains("2023-01-15"));
        assertTrue(lines.get(1).contains("0.00")); // No difference

        assertTrue(lines.get(2).contains("ID002"));
        assertTrue(lines.get(2).contains("200.75"));
        assertTrue(lines.get(2).contains("190.75"));
        assertTrue(lines.get(2).contains("10.00")); // Difference of 10
    }

    @Test
    void testUnmatchedRecordsReportContent() throws IOException {
        reportGeneratorService.generateReports(testResult, tempDir.toString());

        Path unmatchedFile = tempDir.resolve("unmatched_records_20230515_143045.csv");
        List<String> lines = Files.readAllLines(unmatchedFile);

        // Check header
        assertEquals("\"id\",\"amount\",\"date\",\"source\"", lines.get(0));

        // Check data rows
        assertEquals(3, lines.size()); // Header + 2 data rows

        assertTrue(lines.get(1).contains("ID003") || lines.get(1).contains("ID004"));
        assertTrue(lines.get(2).contains("ID003") || lines.get(2).contains("ID004"));

        // Ensure both unmatched records are present
        String allContent = String.join("\n", lines);
        assertTrue(allContent.contains("ID003"));
        assertTrue(allContent.contains("ID004"));
        assertTrue(allContent.contains("300.25"));
        assertTrue(allContent.contains("400.00"));
        assertTrue(allContent.contains("FILE1"));
        assertTrue(allContent.contains("FILE2"));
    }

    @Test
    void testExecutionLogContent() throws IOException {
        reportGeneratorService.generateReports(testResult, tempDir.toString());

        Path logFile = tempDir.resolve("reconciliation_execution_log.txt");
        //String logContent = Files.readString(logFile);
        String logContent = new String(Files.readAllBytes(logFile), StandardCharsets.UTF_8);

        assertTrue(logContent.contains("=== Reconciliation Execution Report ==="));
        assertTrue(logContent.contains("Execution Timestamp: 2023-05-15 14:30:45"));
        assertTrue(logContent.contains("Matched Records: 2"));
        assertTrue(logContent.contains("Unmatched Records: 2"));
        assertTrue(logContent.contains("Total Records Processed: 4"));
        assertTrue(logContent.contains("Success Rate: 50.0%"));
    }

    @Test
    void testExecutionLogAppendMode() throws IOException {
        // Generate reports twice to test append mode
        reportGeneratorService.generateReports(testResult, tempDir.toString());
        reportGeneratorService.generateReports(testResult, tempDir.toString());

        Path logFile = tempDir.resolve("reconciliation_execution_log.txt");
        //String logContent = Files.readString(logFile);
        String logContent = new String(Files.readAllBytes(logFile), StandardCharsets.UTF_8);

        // Should contain two execution reports
        long reportCount = logContent.split("=== Reconciliation Execution Report ===").length - 1;
        assertEquals(2, reportCount);
    }

    @Test
    void testGenerateReportsWithEmptyResults() throws IOException {
        List<ReconciliationResult.MatchedRecord> emptyMatched = new ArrayList<>();
        List<AggregatedRecord> emptyUnmatched = new ArrayList<>();
        ReconciliationResult emptyResult = new ReconciliationResult(emptyMatched, emptyUnmatched,
                LocalDateTime.of(2023, 6, 1, 10, 0, 0));

        reportGeneratorService.generateReports(emptyResult, tempDir.toString());

        // Check matched records file
        Path matchedFile = tempDir.resolve("matched_records_20230601_100000.csv");
        List<String> matchedLines = Files.readAllLines(matchedFile);
        assertEquals(1, matchedLines.size()); // Only header

        // Check unmatched records file
        Path unmatchedFile = tempDir.resolve("unmatched_records_20230601_100000.csv");
        List<String> unmatchedLines = Files.readAllLines(unmatchedFile);
        assertEquals(1, unmatchedLines.size()); // Only header

        // Check execution log
        Path logFile = tempDir.resolve("reconciliation_execution_log.txt");
        //String logContent = Files.readString(logFile);
        String logContent = new String(Files.readAllBytes(logFile), StandardCharsets.UTF_8);
        assertTrue(logContent.contains("Matched Records: 0"));
        assertTrue(logContent.contains("Unmatched Records: 0"));
        assertTrue(logContent.contains("Success Rate: 0.0%"));
    }

    @Test
    void testGenerateReportsWithOnlyMatches() throws IOException {
        List<ReconciliationResult.MatchedRecord> matchedOnly = new ArrayList<>();
        List<AggregatedRecord> noUnmatched = new ArrayList<>();

        AggregatedRecord file1Record = new AggregatedRecord("ID001", new BigDecimal("100.00"), LocalDate.of(2023, 1, 1), "FILE1");
        AggregatedRecord file2Record = new AggregatedRecord("ID001", new BigDecimal("100.00"), LocalDate.of(2023, 1, 1), "FILE2");
        matchedOnly.add(new ReconciliationResult.MatchedRecord("ID001", file1Record, file2Record));

        ReconciliationResult matchesOnlyResult = new ReconciliationResult(matchedOnly, noUnmatched,
                LocalDateTime.of(2023, 7, 1, 15, 30, 0));

        reportGeneratorService.generateReports(matchesOnlyResult, tempDir.toString());

        Path logFile = tempDir.resolve("reconciliation_execution_log.txt");
        //String logContent = Files.readString(logFile);
        String logContent = new String(Files.readAllBytes(logFile), StandardCharsets.UTF_8);
        assertTrue(logContent.contains("Success Rate: 100.0%"));
    }

    @Test
    void testGenerateReportsWithSpecialCharacters() throws IOException {
        List<ReconciliationResult.MatchedRecord> matched = new ArrayList<>();
        List<AggregatedRecord> unmatched = new ArrayList<>();

        // Test with IDs containing special characters
        AggregatedRecord specialRecord = new AggregatedRecord("ID,001\"TEST", new BigDecimal("100.00"),
                LocalDate.of(2023, 1, 1), "FILE1");
        unmatched.add(specialRecord);

        ReconciliationResult specialResult = new ReconciliationResult(matched, unmatched,
                LocalDateTime.now());

        assertDoesNotThrow(() -> {
            reportGeneratorService.generateReports(specialResult, tempDir.toString());
        });
    }

    /*
    @Test
    void testGenerateReportsIOException() {
        // Test with invalid directory path
        String invalidPath = "/nonexistent/directory/path";

        assertThrows(RuntimeException.class, () -> {
            reportGeneratorService.generateReports(testResult, invalidPath);
        });
    }
    */

    @Test
    void testTimestampFormatting() throws IOException {
        ReconciliationResult customTimeResult = new ReconciliationResult(
                new ArrayList<>(), new ArrayList<>(),
                LocalDateTime.of(2023, 12, 25, 23, 59, 59));

        reportGeneratorService.generateReports(customTimeResult, tempDir.toString());

        // Check that files are created with correct timestamp format
        assertTrue(Files.exists(tempDir.resolve("matched_records_20231225_235959.csv")));
        assertTrue(Files.exists(tempDir.resolve("unmatched_records_20231225_235959.csv")));
    }

    @Test
    void testNegativeAmountDifference() throws IOException {
        List<ReconciliationResult.MatchedRecord> matched = new ArrayList<>();

        // File1 has smaller amount than File2
        AggregatedRecord file1Record = new AggregatedRecord("ID001", new BigDecimal("50.00"), LocalDate.of(2023, 1, 1), "FILE1");
        AggregatedRecord file2Record = new AggregatedRecord("ID001", new BigDecimal("75.25"), LocalDate.of(2023, 1, 1), "FILE2");
        matched.add(new ReconciliationResult.MatchedRecord("ID001", file1Record, file2Record));

        ReconciliationResult negativeResult = new ReconciliationResult(matched, new ArrayList<>(), LocalDateTime.now());

        reportGeneratorService.generateReports(negativeResult, tempDir.toString());

        // Find the matched records file
        Path matchedFile = Files.list(tempDir)
                .filter(path -> path.getFileName().toString().startsWith("matched_records_"))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("No value present"));

        List<String> lines = Files.readAllLines(matchedFile);
        assertTrue(lines.get(1).contains("-25.25")); // Negative difference
    }
}
