package com.example.reconciliation.service;

import com.example.reconciliation.model.AggregatedRecord;
import com.example.reconciliation.model.RecordModel;
import com.example.reconciliation.model.ReconciliationResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReconciliationService {

    private static final Logger logger = LoggerFactory.getLogger(ReconciliationService.class);

    public ReconciliationResult reconcile(List<RecordModel> file1Records,
                                          List<RecordModel> file2Records) {
        logger.info("Starting reconciliation with {} records from file1 and {} records from file2",
                file1Records.size(), file2Records.size());

        long startTime = System.currentTimeMillis();

        // Aggregate records by ID for both files - optimized for large datasets
        Map<String, AggregatedRecord> file1Aggregated = aggregateRecords(file1Records, "FILE1");
        Map<String, AggregatedRecord> file2Aggregated = aggregateRecords(file2Records, "FILE2");

        logger.info("Aggregation completed. File1: {} unique IDs, File2: {} unique IDs",
                file1Aggregated.size(), file2Aggregated.size());

        // Find matches and unmatches using HashMaps for O(1) lookup
        List<ReconciliationResult.MatchedRecord> matchedRecords = new ArrayList<>();
        List<AggregatedRecord> unmatchedRecords = new ArrayList<>();

        Set<String> processedIds = new HashSet<>();

        // Process file1 records
        for (Map.Entry<String, AggregatedRecord> entry : file1Aggregated.entrySet()) {
            String id = entry.getKey();
            AggregatedRecord file1Record = entry.getValue();
            AggregatedRecord file2Record = file2Aggregated.get(id);

            if (file2Record != null) {
                // Match found
                matchedRecords.add(new ReconciliationResult.MatchedRecord(id, file1Record, file2Record));
            } else {
                // No match in file2
                unmatchedRecords.add(file1Record);
            }
            processedIds.add(id);
        }

        // Process remaining file2 records (unmatched)
        for (Map.Entry<String, AggregatedRecord> entry : file2Aggregated.entrySet()) {
            String id = entry.getKey();
            if (!processedIds.contains(id)) {
                unmatchedRecords.add(entry.getValue());
            }
        }

        long endTime = System.currentTimeMillis();
        logger.info("Reconciliation completed in {} ms. Matched: {}, Unmatched: {}",
                (endTime - startTime), matchedRecords.size(), unmatchedRecords.size());

        return new ReconciliationResult(matchedRecords, unmatchedRecords, LocalDateTime.now());
    }

    private Map<String, AggregatedRecord> aggregateRecords(List<RecordModel> records, String source) {
        // Use parallel stream for better performance with large datasets
        Map<String, List<RecordModel>> groupedById = records.parallelStream()
                .collect(Collectors.groupingBy(RecordModel::getId));

        Map<String, AggregatedRecord> aggregated = new HashMap<>(groupedById.size());

        for (Map.Entry<String, List<RecordModel>> entry : groupedById.entrySet()) {
            String id = entry.getKey();
            List<RecordModel> recordsForId = entry.getValue();

            // Calculate total amount and use the first date found
            BigDecimal totalAmount = recordsForId.stream()
                    .map(RecordModel::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // Use the date from the first record (assuming same ID should have same date)
            // In production, you might want to validate that all dates are the same
            AggregatedRecord aggregatedRecord = new AggregatedRecord(
                    id,
                    totalAmount,
                    recordsForId.get(0).getDate(),
                    source
            );

            aggregated.put(id, aggregatedRecord);
        }

        return aggregated;
    }
}