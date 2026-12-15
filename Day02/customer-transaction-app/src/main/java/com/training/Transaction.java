package com.training;

import java.math.BigDecimal;
import java.time.LocalDate;

public abstract class Transaction {
    private final int id;
    private final int customerId;
    private final BigDecimal amount;
    private final LocalDate date;

    protected Transaction(int id, int customerId, BigDecimal amount, LocalDate date) {
        if (id <= 0 || customerId <= 0) {
            throw new IllegalArgumentException("Transaction and customer IDs must be positive.");
        }
        if (date == null || date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Enter a date of today or earlier.");
        }
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (amount.scale() > 2) {
            throw new IllegalArgumentException("Use at most two decimal places.");
        }
        this.id = id;
        this.customerId = customerId;
        this.amount = amount.setScale(2);
        this.date = date;
    }

    public int getId() {
        return id;
    }

    public int getCustomerId() {
        return customerId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public abstract BigDecimal signedAmount();

    @Override
    public String toString() {
        String type = signedAmount().signum() > 0 ? "CREDIT" : "DEBIT";
        return "#" + id + "  " + date + "  " + type + "  INR " + amount;
    }
}
