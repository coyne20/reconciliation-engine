package com.example.reconciliation.service;

import com.example.reconciliation.model.AggregatedRecord;
import com.example.reconciliation.model.ReconciliationResult;
import com.opencsv.CSVWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.FileWriter;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ReportGeneratorService {

    private static final Logger logger = LoggerFactory.getLogger(ReportGeneratorService.class);
    private static final DateTimeFormatter FILENAME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private static final DateTimeFormatter LOG_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public void generateReports(ReconciliationResult result, String outputDirectory) throws IOException {
        String timestamp = result.getExecutionTimestamp().format(FILENAME_FORMATTER);

        generateMatchedRecordsReport(result.getMatchedRecords(), outputDirectory, timestamp);
        generateUnmatchedRecordsReport(result.getUnmatchedRecords(), outputDirectory, timestamp);
        generateExecutionLog(result, outputDirectory);

        logger.info("All reports generated successfully in directory: {}", outputDirectory);
    }

    private void generateMatchedRecordsReport(List<ReconciliationResult.MatchedRecord> matchedRecords,
                                              String outputDirectory, String timestamp) throws IOException {
        String filename = outputDirectory + "/matched_records_" + timestamp + ".csv";

        try (CSVWriter writer = new CSVWriter(new FileWriter(filename))) {
            // Write header
            String[] header = {"id", "file1_amount", "file1_date", "file2_amount", "file2_date", "amount_difference"};
            writer.writeNext(header);

            // Write data
            for (ReconciliationResult.MatchedRecord match : matchedRecords) {
                AggregatedRecord file1Record = match.getFile1Record();
                AggregatedRecord file2Record = match.getFile2Record();

                String amountDifference = file1Record.getTotalAmount()
                        .subtract(file2Record.getTotalAmount()).toString();

                String[] row = {
                        match.getId(),
                        file1Record.getTotalAmount().toString(),
                        file1Record.getDate().toString(),
                        file2Record.getTotalAmount().toString(),
                        file2Record.getDate().toString(),
                        amountDifference
                };
                writer.writeNext(row);
            }
        }

        logger.info("Matched records report generated: {} ({} records)", filename, matchedRecords.size());
    }

    private void generateUnmatchedRecordsReport(List<AggregatedRecord> unmatchedRecords,
                                                String outputDirectory, String timestamp) throws IOException {
        String filename = outputDirectory + "/unmatched_records_" + timestamp + ".csv";

        try (CSVWriter writer = new CSVWriter(new FileWriter(filename))) {
            // Write header
            String[] header = {"id", "amount", "date", "source"};
            writer.writeNext(header);

            // Write data
            for (AggregatedRecord record : unmatchedRecords) {
                String[] row = {
                        record.getId(),
                        record.getTotalAmount().toString(),
                        record.getDate().toString(),
                        record.getSource()
                };
                writer.writeNext(row);
            }
        }

        logger.info("Unmatched records report generated: {} ({} records)", filename, unmatchedRecords.size());
    }

    private void generateExecutionLog(ReconciliationResult result, String outputDirectory) throws IOException {
        String filename = outputDirectory + "/reconciliation_execution_log.txt";

        try (FileWriter writer = new FileWriter(filename, true)) { // Append mode
            writer.write("=== Reconciliation Execution Report ===\n");
            writer.write("Execution Timestamp: " + result.getExecutionTimestamp().format(LOG_FORMATTER) + "\n");
            writer.write("Matched Records: " + result.getMatchedCount() + "\n");
            writer.write("Unmatched Records: " + result.getUnmatchedCount() + "\n");
            writer.write("Total Records Processed: " + (result.getMatchedCount() + result.getUnmatchedCount()) + "\n");
            writer.write("Success Rate: " + calculateSuccessRate(result) + "%\n");
            writer.write("===========================================\n\n");
        }

        logger.info("Execution log updated: {}", filename);
    }

    private double calculateSuccessRate(ReconciliationResult result) {
        long total = result.getMatchedCount() + result.getUnmatchedCount();
        if (total == 0) return 0.0;
        return Math.round((double) result.getMatchedCount() / total * 100.0 * 100.0) / 100.0;
    }
}