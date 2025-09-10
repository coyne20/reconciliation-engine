package com.example.reconciliation.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;

class RecordModelTest {

    private RecordModel record1;
    private RecordModel record2;
    private RecordModel record3;

    @BeforeEach
    void setUp() {
        record1 = new RecordModel("ID001", new BigDecimal("100.50"), LocalDate.of(2023, 1, 15));
        record2 = new RecordModel("ID001", new BigDecimal("100.50"), LocalDate.of(2023, 1, 15));
        record3 = new RecordModel("ID002", new BigDecimal("200.75"), LocalDate.of(2023, 2, 20));
    }

    @Test
    void testDefaultConstructor() {
        RecordModel record = new RecordModel();
        assertNull(record.getId());
        assertNull(record.getAmount());
        assertNull(record.getDate());
    }

    @Test
    void testParameterizedConstructor() {
        assertEquals("ID001", record1.getId());
        assertEquals(new BigDecimal("100.50"), record1.getAmount());
        assertEquals(LocalDate.of(2023, 1, 15), record1.getDate());
    }

    @Test
    void testGettersAndSetters() {
        RecordModel record = new RecordModel();

        record.setId("TEST001");
        record.setAmount(new BigDecimal("500.25"));
        record.setDate(LocalDate.of(2023, 3, 10));

        assertEquals("TEST001", record.getId());
        assertEquals(new BigDecimal("500.25"), record.getAmount());
        assertEquals(LocalDate.of(2023, 3, 10), record.getDate());
    }

    @Test
    void testEquals() {
        // Same values should be equal
        assertTrue(record1.equals(record2));
        assertTrue(record2.equals(record1));

        // Different values should not be equal
        assertFalse(record1.equals(record3));
        assertFalse(record3.equals(record1));

        // Self equality
        assertTrue(record1.equals(record1));

        // Null comparison
        assertFalse(record1.equals(null));

        // Different class comparison
        assertFalse(record1.equals("string"));
    }

    @Test
    void testHashCode() {
        // Equal objects should have equal hash codes
        assertEquals(record1.hashCode(), record2.hashCode());

        // Different objects may have different hash codes (not guaranteed but likely)
        assertNotEquals(record1.hashCode(), record3.hashCode());
    }

    @Test
    void testToString() {
        String toString = record1.toString();
        assertTrue(toString.contains("ID001"));
        assertTrue(toString.contains("100.50"));
        assertTrue(toString.contains("2023-01-15"));
        assertTrue(toString.contains("RecordModel"));
    }

    @Test
    void testEqualsWithNullFields() {
        RecordModel recordWithNulls1 = new RecordModel(null, null, null);
        RecordModel recordWithNulls2 = new RecordModel(null, null, null);

        assertTrue(recordWithNulls1.equals(recordWithNulls2));
        assertFalse(recordWithNulls1.equals(record1));
    }

    @Test
    void testEqualsWithPartialNulls() {
        RecordModel partialNull1 = new RecordModel("ID001", null, LocalDate.of(2023, 1, 15));
        RecordModel partialNull2 = new RecordModel("ID001", null, LocalDate.of(2023, 1, 15));
        RecordModel partialNull3 = new RecordModel("ID001", new BigDecimal("100.50"), LocalDate.of(2023, 1, 15));

        assertTrue(partialNull1.equals(partialNull2));
        assertFalse(partialNull1.equals(partialNull3));
    }
}
