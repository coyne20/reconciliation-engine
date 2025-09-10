package com.example.reconciliation.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class RecordModel {
    private String id;
    private BigDecimal amount;
    private LocalDate date;

    public RecordModel() {}

    public RecordModel(String id, BigDecimal amount, LocalDate date) {
        this.id = id;
        this.amount = amount;
        this.date = date;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        RecordModel that = (RecordModel) obj;
        return Objects.equals(id, that.id) &&
                Objects.equals(amount, that.amount) &&
                Objects.equals(date, that.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, amount, date);
    }

    @Override
    public String toString() {
        return "RecordModel{" +
                "id='" + id + '\'' +
                ", amount=" + amount +
                ", date=" + date +
                '}';
    }
}