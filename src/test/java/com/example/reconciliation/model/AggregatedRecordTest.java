package com.example.reconciliation.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;

class AggregatedRecordTest {

    private AggregatedRecord record1;
    private AggregatedRecord record2;

    @BeforeEach
    void setUp() {
        record1 = new AggregatedRecord("ID001", new BigDecimal("100.50"), LocalDate.of(2023, 1, 15), "FILE1");
        record2 = new AggregatedRecord("ID001", new BigDecimal("100.50"), LocalDate.of(2023, 1, 15), "FILE1");
    }

    @Test
    void testDefaultConstructor() {
        AggregatedRecord record = new AggregatedRecord();
        assertNull(record.getId());
        assertNull(record.getTotalAmount());
        assertNull(record.getDate());
        assertNull(record.getSource());
    }

    @Test
    void testParameterizedConstructor() {
        assertEquals("ID001", record1.getId());
        assertEquals(new BigDecimal("100.50"), record1.getTotalAmount());
        assertEquals(LocalDate.of(2023, 1, 15), record1.getDate());
        assertEquals("FILE1", record1.getSource());
    }

    @Test
    void testGettersAndSetters() {
        AggregatedRecord record = new AggregatedRecord();

        record.setId("TEST001");
        record.setTotalAmount(new BigDecimal("500.25"));
        record.setDate(LocalDate.of(2023, 3, 10));
        record.setSource("FILE2");

        assertEquals("TEST001", record.getId());
        assertEquals(new BigDecimal("500.25"), record.getTotalAmount());
        assertEquals(LocalDate.of(2023, 3, 10), record.getDate());
        assertEquals("FILE2", record.getSource());
    }

    @Test
    void testAddAmountToNull() {
        AggregatedRecord record = new AggregatedRecord();
        record.addAmount(new BigDecimal("100.00"));

        assertEquals(new BigDecimal("100.00"), record.getTotalAmount());
    }

    @Test
    void testAddAmountToExisting() {
        record1.addAmount(new BigDecimal("50.25"));

        assertEquals(new BigDecimal("150.75"), record1.getTotalAmount());
    }

    @Test
    void testAddMultipleAmounts() {
        AggregatedRecord record = new AggregatedRecord();
        record.addAmount(new BigDecimal("100.00"));
        record.addAmount(new BigDecimal("200.50"));
        record.addAmount(new BigDecimal("75.25"));

        assertEquals(new BigDecimal("375.75"), record.getTotalAmount());
    }

    @Test
    void testEquals() {
        assertTrue(record1.equals(record2));
        assertTrue(record2.equals(record1));

        AggregatedRecord different = new AggregatedRecord("ID002", new BigDecimal("200.00"), LocalDate.of(2023, 2, 20), "FILE2");
        assertFalse(record1.equals(different));

        assertTrue(record1.equals(record1));
        assertFalse(record1.equals(null));
        assertFalse(record1.equals("string"));
    }

    @Test
    void testHashCode() {
        assertEquals(record1.hashCode(), record2.hashCode());
    }

    @Test
    void testToString() {
        String toString = record1.toString();
        assertTrue(toString.contains("ID001"));
        assertTrue(toString.contains("100.50"));
        assertTrue(toString.contains("2023-01-15"));
        assertTrue(toString.contains("FILE1"));
        assertTrue(toString.contains("AggregatedRecord"));
    }

    @Test
    void testEqualsWithDifferentSource() {
        AggregatedRecord differentSource = new AggregatedRecord("ID001", new BigDecimal("100.50"),
                LocalDate.of(2023, 1, 15), "FILE2");
        assertFalse(record1.equals(differentSource));
    }

    @Test
    void testEqualsWithDifferentAmount() {
        AggregatedRecord differentAmount = new AggregatedRecord("ID001", new BigDecimal("200.50"),
                LocalDate.of(2023, 1, 15), "FILE1");
        assertFalse(record1.equals(differentAmount));
    }

    @Test
    void testEqualsWithDifferentDate() {
        AggregatedRecord differentDate = new AggregatedRecord("ID001", new BigDecimal("100.50"),
                LocalDate.of(2023, 2, 15), "FILE1");
        assertFalse(record1.equals(differentDate));
    }
}
