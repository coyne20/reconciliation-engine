package com.example.reconciliation.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class AggregatedRecord {
    private String id;
    private BigDecimal totalAmount;
    private LocalDate date;
    private String source; // Track which file this came from

    public AggregatedRecord() {}

    public AggregatedRecord(String id, BigDecimal totalAmount, LocalDate date, String source) {
        this.id = id;
        this.totalAmount = totalAmount;
        this.date = date;
        this.source = source;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public void addAmount(BigDecimal amount) {
        if (this.totalAmount == null) {
            this.totalAmount = amount;
        } else {
            this.totalAmount = this.totalAmount.add(amount);
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        AggregatedRecord that = (AggregatedRecord) obj;
        return Objects.equals(id, that.id) &&
                Objects.equals(totalAmount, that.totalAmount) &&
                Objects.equals(date, that.date) &&
                Objects.equals(source, that.source);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, totalAmount, date, source);
    }

    @Override
    public String toString() {
        return "AggregatedRecord{" +
                "id='" + id + '\'' +
                ", totalAmount=" + totalAmount +
                ", date=" + date +
                ", source='" + source + '\'' +
                '}';
    }
}