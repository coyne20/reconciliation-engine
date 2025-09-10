package com.example.reconciliation.engine;

import com.example.reconciliation.model.RecordModel;
import com.example.reconciliation.model.ReconciliationResult;
import com.example.reconciliation.service.CsvReaderService;
import com.example.reconciliation.service.ReconciliationService;
import com.example.reconciliation.service.ReportGeneratorService;
import com.opencsv.exceptions.CsvException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@Component
public class ReconciliationEngine {

    private static final Logger logger = LoggerFactory.getLogger(ReconciliationEngine.class);

    @Autowired
    private CsvReaderService csvReaderService;

    @Autowired
    private ReconciliationService reconciliationService;

    @Autowired
    private ReportGeneratorService reportGeneratorService;

    public void executeReconciliation(String file1Path, String file2Path, String outputDirectory) {
        try {
            logger.info("Starting reconciliation process...");
            logger.info("File 1: {}", file1Path);
            logger.info("File 2: {}", file2Path);
            logger.info("Output Directory: {}", outputDirectory);

            // Read CSV files
            List<RecordModel> file1Records = csvReaderService.readCsvFile(file1Path);
            List<RecordModel> file2Records = csvReaderService.readCsvFile(file2Path);

            // Perform reconciliation
            ReconciliationResult result = reconciliationService.reconcile(file1Records, file2Records);

            // Generate reports
            reportGeneratorService.generateReports(result, outputDirectory);

            logger.info("Reconciliation process completed successfully!");
            logger.info("Summary - Matched: {}, Unmatched: {}",
                    result.getMatchedCount(), result.getUnmatchedCount());

        } catch (IOException e) {
            logger.error("IO Error during reconciliation: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to process files", e);
        } catch (Exception e) {
            logger.error("Unexpected error during reconciliation: {}", e.getMessage(), e);
            throw new RuntimeException("Reconciliation process failed", e);
        }
    }
}