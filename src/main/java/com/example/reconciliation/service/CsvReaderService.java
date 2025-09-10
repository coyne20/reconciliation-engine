package com.example.reconciliation.service;

import com.example.reconciliation.model.RecordModel;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Service
public class CsvReaderService {

    private static final Logger logger = LoggerFactory.getLogger(CsvReaderService.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public List<RecordModel> readCsvFile(String filePath) throws IOException {
        logger.info("Reading CSV file: {}", filePath);
        List<RecordModel> records = new ArrayList<>();

        try (CSVReader csvReader = new CSVReader(new FileReader(filePath))) {
            String[] header = csvReader.readNext(); // Skip header
            if (header == null) {
                throw new IOException("CSV file is empty: " + filePath);
            }

            validateHeader(header);

            String[] nextRecord;
            int lineNumber = 2; // Starting from line 2 (after header)

            while ((nextRecord = csvReader.readNext()) != null) {
                try {
                    RecordModel record = parseRecord(nextRecord, lineNumber);
                    if (record != null) {
                        records.add(record);
                    }
                } catch (Exception e) {
                    logger.warn("Skipping invalid record at line {}: {}", lineNumber, e.getMessage());
                }
                lineNumber++;
            }
        } catch (CsvException e) {
            throw new IOException("CSV parsing error: " + e.getMessage(), e);
        }

        logger.info("Successfully read {} records from {}", records.size(), filePath);
        return records;
    }

    private void validateHeader(String[] header) throws IOException {
        if (header.length != 3) {
            throw new IOException("Invalid CSV format. Expected 3 columns (id, amount, date), found " + header.length);
        }

        // Normalize header names for comparison
        String[] normalizedHeader = new String[header.length];
        for (int i = 0; i < header.length; i++) {
            normalizedHeader[i] = header[i].trim().toLowerCase();
        }

        if (!("id".equals(normalizedHeader[0]) && "amount".equals(normalizedHeader[1]) && "date".equals(normalizedHeader[2]))) {
            throw new IOException("Invalid CSV header. Expected: id, amount, date");
        }
    }

    private RecordModel parseRecord(String[] record, int lineNumber) {
        if (record.length != 3) {
            throw new IllegalArgumentException("Invalid record format at line " + lineNumber +
                    ". Expected 3 fields, found " + record.length);
        }

        String id = record[0] != null ? record[0].trim() : "";
        if (id.isEmpty()) {
            throw new IllegalArgumentException("ID cannot be empty at line " + lineNumber);
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(record[1].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid amount format at line " + lineNumber + ": " + record[1]);
        }

        LocalDate date;
        try {
            date = LocalDate.parse(record[2].trim(), DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format at line " + lineNumber +
                    ". Expected yyyy-MM-dd, found: " + record[2]);
        }

        return new RecordModel(id, amount, date);
    }
}