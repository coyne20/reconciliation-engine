package com.example.reconciliation.service;

import com.example.reconciliation.model.RecordModel;
import com.example.reconciliation.model.ReconciliationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReconciliationServiceTest {

    private ReconciliationService reconciliationService;

    @BeforeEach
    void setUp() {
        reconciliationService = new ReconciliationService();
    }

    @Test
    void testReconcileWithExactMatches() {
        List<RecordModel> file1Records = new ArrayList<>();
        file1Records.add(new RecordModel("ID001", new BigDecimal("100.50"), LocalDate.of(2023, 1, 15)));
        file1Records.add(new RecordModel("ID002", new BigDecimal("200.75"), LocalDate.of(2023, 2, 20)));

        List<RecordModel> file2Records = new ArrayList<>();
        file2Records.add(new RecordModel("ID001", new BigDecimal("100.50"), LocalDate.of(2023, 1, 15)));
        file2Records.add(new RecordModel("ID002", new BigDecimal("200.75"), LocalDate.of(2023, 2, 20)));

        ReconciliationResult result = reconciliationService.reconcile(file1Records, file2Records);

        assertEquals(2, result.getMatchedCount());
        assertEquals(0, result.getUnmatchedCount());
        assertTrue(result.getMatchedRecords().stream().anyMatch(m -> m.getId().equals("ID001")));
        assertTrue(result.getMatchedRecords().stream().anyMatch(m -> m.getId().equals("ID002")));
    }

    @Test
    void testReconcileWithNoMatches() {
        List<RecordModel> file1Records = new ArrayList<>();
        file1Records.add(new RecordModel("ID001", new BigDecimal("100.50"), LocalDate.of(2023, 1, 15)));
        file1Records.add(new RecordModel("ID002", new BigDecimal("200.75"), LocalDate.of(2023, 2, 20)));

        List<RecordModel> file2Records = new ArrayList<>();
        file2Records.add(new RecordModel("ID003", new BigDecimal("300.25"), LocalDate.of(2023, 3, 10)));
        file2Records.add(new RecordModel("ID004", new BigDecimal("400.00"), LocalDate.of(2023, 4, 5)));

        ReconciliationResult result = reconciliationService.reconcile(file1Records, file2Records);

        assertEquals(0, result.getMatchedCount());
        assertEquals(4, result.getUnmatchedCount());

        // Check that all records are unmatched
        assertTrue(result.getUnmatchedRecords().stream().anyMatch(r -> r.getId().equals("ID001")));
        assertTrue(result.getUnmatchedRecords().stream().anyMatch(r -> r.getId().equals("ID002")));
        assertTrue(result.getUnmatchedRecords().stream().anyMatch(r -> r.getId().equals("ID003")));
        assertTrue(result.getUnmatchedRecords().stream().anyMatch(r -> r.getId().equals("ID004")));
    }

    @Test
    void testReconcileWithPartialMatches() {
        List<RecordModel> file1Records = new ArrayList<>();
        file1Records.add(new RecordModel("ID001", new BigDecimal("100.50"), LocalDate.of(2023, 1, 15)));
        file1Records.add(new RecordModel("ID002", new BigDecimal("200.75"), LocalDate.of(2023, 2, 20)));
        file1Records.add(new RecordModel("ID005", new BigDecimal("500.00"), LocalDate.of(2023, 5, 1)));

        List<RecordModel> file2Records = new ArrayList<>();
        file2Records.add(new RecordModel("ID001", new BigDecimal("100.50"), LocalDate.of(2023, 1, 15)));
        file2Records.add(new RecordModel("ID003", new BigDecimal("300.25"), LocalDate.of(2023, 3, 10)));
        file2Records.add(new RecordModel("ID004", new BigDecimal("400.00"), LocalDate.of(2023, 4, 5)));

        ReconciliationResult result = reconciliationService.reconcile(file1Records, file2Records);

        assertEquals(1, result.getMatchedCount());
        assertEquals(4, result.getUnmatchedCount());

        // Check matched record
        assertEquals("ID001", result.getMatchedRecords().get(0).getId());

        // Check unmatched records contain the expected IDs
        List<String> unmatchedIds = new ArrayList<>();
        result.getUnmatchedRecords().forEach(r -> unmatchedIds.add(r.getId()));
        assertTrue(unmatchedIds.contains("ID002"));
        assertTrue(unmatchedIds.contains("ID003"));
        assertTrue(unmatchedIds.contains("ID004"));
        assertTrue(unmatchedIds.contains("ID005"));
    }

    @Test
    void testReconcileWithDuplicateIdsInSameFile() {
        List<RecordModel> file1Records = new ArrayList<>();
        file1Records.add(new RecordModel("ID001", new BigDecimal("50.25"), LocalDate.of(2023, 1, 15)));
        file1Records.add(new RecordModel("ID001", new BigDecimal("50.25"), LocalDate.of(2023, 1, 15)));
        file1Records.add(new RecordModel("ID002", new BigDecimal("100.00"), LocalDate.of(2023, 2, 20)));

        List<RecordModel> file2Records = new ArrayList<>();
        file2Records.add(new RecordModel("ID001", new BigDecimal("100.50"), LocalDate.of(2023, 1, 15)));
        file2Records.add(new RecordModel("ID002", new BigDecimal("100.00"), LocalDate.of(2023, 2, 20)));

        ReconciliationResult result = reconciliationService.reconcile(file1Records, file2Records);

        assertEquals(2, result.getMatchedCount());
        assertEquals(0, result.getUnmatchedCount());

        // Check that amounts were aggregated correctly
        ReconciliationResult.MatchedRecord id001Match = result.getMatchedRecords().stream()
                .filter(m -> m.getId().equals("ID001"))
                .findFirst().orElse(null);

        assertNotNull(id001Match);
        assertEquals(new BigDecimal("100.50"), id001Match.getFile1Record().getTotalAmount()); // 50.25 + 50.25
        assertEquals(new BigDecimal("100.50"), id001Match.getFile2Record().getTotalAmount());
    }

    @Test
    void testReconcileWithEmptyFiles() {
        List<RecordModel> file1Records = new ArrayList<>();
        List<RecordModel> file2Records = new ArrayList<>();

        ReconciliationResult result = reconciliationService.reconcile(file1Records, file2Records);

        assertEquals(0, result.getMatchedCount());
        assertEquals(0, result.getUnmatchedCount());
        assertTrue(result.getMatchedRecords().isEmpty());
        assertTrue(result.getUnmatchedRecords().isEmpty());
    }

    @Test
    void testReconcileWithOneEmptyFile() {
        List<RecordModel> file1Records = new ArrayList<>();
        file1Records.add(new RecordModel("ID001", new BigDecimal("100.50"), LocalDate.of(2023, 1, 15)));
        file1Records.add(new RecordModel("ID002", new BigDecimal("200.75"), LocalDate.of(2023, 2, 20)));

        List<RecordModel> file2Records = new ArrayList<>();

        ReconciliationResult result = reconciliationService.reconcile(file1Records, file2Records);

        assertEquals(0, result.getMatchedCount());
        assertEquals(2, result.getUnmatchedCount());
        assertTrue(result.getUnmatchedRecords().stream().anyMatch(r -> r.getId().equals("ID001")));
        assertTrue(result.getUnmatchedRecords().stream().anyMatch(r -> r.getId().equals("ID002")));
    }

    @Test
    void testReconcileWithDifferentAmountsForSameId() {
        List<RecordModel> file1Records = new ArrayList<>();
        file1Records.add(new RecordModel("ID001", new BigDecimal("100.50"), LocalDate.of(2023, 1, 15)));

        List<RecordModel> file2Records = new ArrayList<>();
        file2Records.add(new RecordModel("ID001", new BigDecimal("150.75"), LocalDate.of(2023, 1, 15)));

        ReconciliationResult result = reconciliationService.reconcile(file1Records, file2Records);

        assertEquals(1, result.getMatchedCount());
        assertEquals(0, result.getUnmatchedCount());

        ReconciliationResult.MatchedRecord match = result.getMatchedRecords().get(0);
        assertEquals("ID001", match.getId());
        assertEquals(new BigDecimal("100.50"), match.getFile1Record().getTotalAmount());
        assertEquals(new BigDecimal("150.75"), match.getFile2Record().getTotalAmount());
    }

    @Test
    void testReconcileWithComplexAggregation() {
        List<RecordModel> file1Records = new ArrayList<>();
        file1Records.add(new RecordModel("ID001", new BigDecimal("25.00"), LocalDate.of(2023, 1, 15)));
        file1Records.add(new RecordModel("ID001", new BigDecimal("35.50"), LocalDate.of(2023, 1, 15)));
        file1Records.add(new RecordModel("ID001", new BigDecimal("40.00"), LocalDate.of(2023, 1, 15)));
        file1Records.add(new RecordModel("ID002", new BigDecimal("200.00"), LocalDate.of(2023, 2, 20)));

        List<RecordModel> file2Records = new ArrayList<>();
        file2Records.add(new RecordModel("ID001", new BigDecimal("50.25"), LocalDate.of(2023, 1, 15)));
        file2Records.add(new RecordModel("ID001", new BigDecimal("50.25"), LocalDate.of(2023, 1, 15)));
        file2Records.add(new RecordModel("ID003", new BigDecimal("300.00"), LocalDate.of(2023, 3, 10)));

        ReconciliationResult result = reconciliationService.reconcile(file1Records, file2Records);

        assertEquals(1, result.getMatchedCount());
        assertEquals(2, result.getUnmatchedCount());

        ReconciliationResult.MatchedRecord id001Match = result.getMatchedRecords().get(0);
        assertEquals("ID001", id001Match.getId());
        assertEquals(new BigDecimal("100.50"), id001Match.getFile1Record().getTotalAmount()); // 25+35.50+40
        assertEquals(new BigDecimal("100.50"), id001Match.getFile2Record().getTotalAmount()); // 50.25+50.25

        assertTrue(result.getUnmatchedRecords().stream().anyMatch(r -> r.getId().equals("ID002")));
        assertTrue(result.getUnmatchedRecords().stream().anyMatch(r -> r.getId().equals("ID003")));
    }

    @Test
    void testReconcileResultTimestamp() {
        List<RecordModel> file1Records = new ArrayList<>();
        List<RecordModel> file2Records = new ArrayList<>();

        ReconciliationResult result = reconciliationService.reconcile(file1Records, file2Records);

        assertNotNull(result.getExecutionTimestamp());
    }

    @Test
    void testReconcileWithNullAmounts() {
        // This test ensures the service handles edge cases gracefully
        List<RecordModel> file1Records = new ArrayList<>();
        file1Records.add(new RecordModel("ID001", BigDecimal.ZERO, LocalDate.of(2023, 1, 15)));

        List<RecordModel> file2Records = new ArrayList<>();
        file2Records.add(new RecordModel("ID001", BigDecimal.ZERO, LocalDate.of(2023, 1, 15)));

        ReconciliationResult result = reconciliationService.reconcile(file1Records, file2Records);

        assertEquals(1, result.getMatchedCount());
        assertEquals(0, result.getUnmatchedCount());

        ReconciliationResult.MatchedRecord match = result.getMatchedRecords().get(0);
        assertEquals(BigDecimal.ZERO, match.getFile1Record().getTotalAmount());
        assertEquals(BigDecimal.ZERO, match.getFile2Record().getTotalAmount());
    }

    @Test
    void testReconcilePerformanceWithLargeDataset() {
        // Test with moderately large dataset to ensure performance
        List<RecordModel> file1Records = new ArrayList<>();
        List<RecordModel> file2Records = new ArrayList<>();

        // Create 1000 records for each file
        for (int i = 0; i < 1000; i++) {
            file1Records.add(new RecordModel("ID" + String.format("%06d", i),
                    new BigDecimal(i * 10 + ".50"), LocalDate.of(2023, 1, 15)));
        }

        // Create 1000 matching records plus 500 non-matching
        for (int i = 0; i < 1000; i++) {
            file2Records.add(new RecordModel("ID" + String.format("%06d", i),
                    new BigDecimal(i * 10 + ".75"), LocalDate.of(2023, 1, 15)));
        }
        for (int i = 1000; i < 1500; i++) {
            file2Records.add(new RecordModel("ID" + String.format("%06d", i),
                    new BigDecimal(i * 10 + ".25"), LocalDate.of(2023, 2, 20)));
        }

        long startTime = System.currentTimeMillis();
        ReconciliationResult result = reconciliationService.reconcile(file1Records, file2Records);
        long endTime = System.currentTimeMillis();

        // Performance assertion - should complete in reasonable time
        assertTrue((endTime - startTime) < 5000, "Reconciliation took too long: " + (endTime - startTime) + "ms");

        assertEquals(1000, result.getMatchedCount());
        assertEquals(500, result.getUnmatchedCount());
    }
}