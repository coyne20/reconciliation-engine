package com.example.reconciliation.model;

import java.time.LocalDateTime;
import java.util.List;

public class ReconciliationResult {
    private final List<MatchedRecord> matchedRecords;
    private final List<AggregatedRecord> unmatchedRecords;
    private final long matchedCount;
    private final long unmatchedCount;
    private final LocalDateTime executionTimestamp;

    public ReconciliationResult(List<MatchedRecord> matchedRecords,
                                List<AggregatedRecord> unmatchedRecords,
                                LocalDateTime executionTimestamp) {
        this.matchedRecords = matchedRecords;
        this.unmatchedRecords = unmatchedRecords;
        this.matchedCount = matchedRecords.size();
        this.unmatchedCount = unmatchedRecords.size();
        this.executionTimestamp = executionTimestamp;
    }

    public List<MatchedRecord> getMatchedRecords() {
        return matchedRecords;
    }

    public List<AggregatedRecord> getUnmatchedRecords() {
        return unmatchedRecords;
    }

    public long getMatchedCount() {
        return matchedCount;
    }

    public long getUnmatchedCount() {
        return unmatchedCount;
    }

    public LocalDateTime getExecutionTimestamp() {
        return executionTimestamp;
    }

    public static class MatchedRecord {
        private final String id;
        private final AggregatedRecord file1Record;
        private final AggregatedRecord file2Record;

        public MatchedRecord(String id, AggregatedRecord file1Record, AggregatedRecord file2Record) {
            this.id = id;
            this.file1Record = file1Record;
            this.file2Record = file2Record;
        }

        public String getId() {
            return id;
        }

        public AggregatedRecord getFile1Record() {
            return file1Record;
        }

        public AggregatedRecord getFile2Record() {
            return file2Record;
        }
    }
}