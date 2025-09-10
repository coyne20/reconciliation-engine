package com.example.reconciliation.service;

import com.example.reconciliation.model.RecordModel;
import com.opencsv.exceptions.CsvException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvReaderServiceTest {

    @TempDir
    Path tempDir;

    private CsvReaderService csvReaderService;

    @BeforeEach
    void setUp() {
        csvReaderService = new CsvReaderService();
    }

    @Test
    void testReadValidCsvFile() throws IOException, CsvException {
        // Create test CSV content
        String csvContent = "id,amount,date\n" +
                "ID001,100.50,2023-01-15\n" +
                "ID002,200.75,2023-02-20\n" +
                "ID003,50.00,2023-03-10\n";

        Path csvFile = tempDir.resolve("test.csv");
        Files.write(csvFile, csvContent.getBytes());

        List<RecordModel> records = csvReaderService.readCsvFile(csvFile.toString());

        assertEquals(3, records.size());

        RecordModel record1 = records.get(0);
        assertEquals("ID001", record1.getId());
        assertEquals(new BigDecimal("100.50"), record1.getAmount());
        assertEquals(LocalDate.of(2023, 1, 15), record1.getDate());

        RecordModel record2 = records.get(1);
        assertEquals("ID002", record2.getId());
        assertEquals(new BigDecimal("200.75"), record2.getAmount());
        assertEquals(LocalDate.of(2023, 2, 20), record2.getDate());
    }

    @Test
    void testReadCsvWithDuplicateIds() throws IOException, CsvException {
        String csvContent = "id,amount,date\n" +
                "ID001,100.50,2023-01-15\n" +
                "ID001,50.25,2023-01-15\n" +
                "ID002,200.75,2023-02-20\n";

        Path csvFile = tempDir.resolve("test_duplicates.csv");
        Files.write(csvFile, csvContent.getBytes());

        List<RecordModel> records = csvReaderService.readCsvFile(csvFile.toString());

        assertEquals(3, records.size());
        assertEquals("ID001", records.get(0).getId());
        assertEquals("ID001", records.get(1).getId());
        assertEquals("ID002", records.get(2).getId());
    }

    @Test
    void testReadEmptyFile() {
        Path emptyFile = tempDir.resolve("empty.csv");

        assertThrows(IOException.class, () -> {
            csvReaderService.readCsvFile(emptyFile.toString());
        });
    }

    @Test
    void testReadFileWithOnlyHeader() throws IOException, CsvException {
        String csvContent = "id,amount,date\n";

        Path csvFile = tempDir.resolve("header_only.csv");
        Files.write(csvFile, csvContent.getBytes());

        List<RecordModel> records = csvReaderService.readCsvFile(csvFile.toString());

        assertTrue(records.isEmpty());
    }

    @Test
    void testReadFileWithInvalidHeader() throws IOException {
        String csvContent = "invalid,header,names\n" +
                "ID001,100.50,2023-01-15\n";

        Path csvFile = tempDir.resolve("invalid_header.csv");
        Files.write(csvFile, csvContent.getBytes());

        assertThrows(IOException.class, () -> {
            csvReaderService.readCsvFile(csvFile.toString());
        });
    }

    @Test
    void testReadFileWithWrongNumberOfColumns() throws IOException {
        String csvContent = "id,amount\n" +
                "ID001,100.50\n";

        Path csvFile = tempDir.resolve("wrong_columns.csv");
        Files.write(csvFile, csvContent.getBytes());

        assertThrows(IOException.class, () -> {
            csvReaderService.readCsvFile(csvFile.toString());
        });
    }

    @Test
    void testReadFileWithInvalidAmount() throws IOException, CsvException {
        String csvContent = "id,amount,date\n" +
                "ID001,invalid_amount,2023-01-15\n" +
                "ID002,200.75,2023-02-20\n";

        Path csvFile = tempDir.resolve("invalid_amount.csv");
        Files.write(csvFile, csvContent.getBytes());

        // Should skip invalid record and continue with valid ones
        List<RecordModel> records = csvReaderService.readCsvFile(csvFile.toString());
        assertEquals(1, records.size());
        assertEquals("ID002", records.get(0).getId());
    }

    @Test
    void testReadFileWithInvalidDate() throws IOException, CsvException {
        String csvContent = "id,amount,date\n" +
                "ID001,100.50,invalid-date\n" +
                "ID002,200.75,2023-02-20\n";

        Path csvFile = tempDir.resolve("invalid_date.csv");
        Files.write(csvFile, csvContent.getBytes());

        List<RecordModel> records = csvReaderService.readCsvFile(csvFile.toString());
        assertEquals(1, records.size());
        assertEquals("ID002", records.get(0).getId());
    }

    @Test
    void testReadFileWithEmptyId() throws IOException, CsvException {
        String csvContent = "id,amount,date\n" +
                ",100.50,2023-01-15\n" +
                "ID002,200.75,2023-02-20\n";

        Path csvFile = tempDir.resolve("empty_id.csv");
        Files.write(csvFile, csvContent.getBytes());

        List<RecordModel> records = csvReaderService.readCsvFile(csvFile.toString());
        assertEquals(1, records.size());
        assertEquals("ID002", records.get(0).getId());
    }

    @Test
    void testReadFileWithWhitespace() throws IOException, CsvException {
        String csvContent = "id,amount,date\n" +
                " ID001 , 100.50 , 2023-01-15 \n" +
                "ID002,200.75,2023-02-20\n";

        Path csvFile = tempDir.resolve("whitespace.csv");
        Files.write(csvFile, csvContent.getBytes());

        List<RecordModel> records = csvReaderService.readCsvFile(csvFile.toString());
        assertEquals(2, records.size());
        assertEquals("ID001", records.get(0).getId());
        assertEquals(new BigDecimal("100.50"), records.get(0).getAmount());
    }

    @Test
    void testReadNonExistentFile() {
        String nonExistentFile = tempDir.resolve("nonexistent.csv").toString();

        assertThrows(IOException.class, () -> {
            csvReaderService.readCsvFile(nonExistentFile);
        });
    }

    @Test
    void testReadFileWithMixedCaseHeader() throws IOException {
        String csvContent = "ID,Amount,Date\n" +
                "ID001,100.50,2023-01-15\n";

        Path csvFile = tempDir.resolve("mixed_case_header.csv");
        Files.write(csvFile, csvContent.getBytes());

        List<RecordModel> records = csvReaderService.readCsvFile(csvFile.toString());
        assertEquals(1, records.size());
        assertEquals("ID001", records.get(0).getId());
    }

    @Test
    void testReadFileWithIncompleteRecord() throws IOException {
        String csvContent = "id,amount,date\n" +
                "ID001,100.50\n" +  // Missing date
                "ID002,200.75,2023-02-20\n";

        Path csvFile = tempDir.resolve("incomplete_record.csv");
        Files.write(csvFile, csvContent.getBytes());

        List<RecordModel> records = csvReaderService.readCsvFile(csvFile.toString());
        assertEquals(1, records.size());
        assertEquals("ID002", records.get(0).getId());
    }
}