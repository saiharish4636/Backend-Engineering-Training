package com.training;

import java.math.BigDecimal;
import java.util.List;

public record Summary(int count, BigDecimal credit, BigDecimal debit) {
    public static Summary from(List<Transaction> transactions) {
        BigDecimal credit = BigDecimal.ZERO.setScale(2);
        BigDecimal debit = BigDecimal.ZERO.setScale(2);

        for (Transaction transaction : transactions) {
            BigDecimal amount = transaction.signedAmount();
            if (amount.signum() > 0) {
                credit = credit.add(amount);
            } else {
                debit = debit.add(amount.abs());
            }
        }
        return new Summary(transactions.size(), credit, debit);
    }

    public BigDecimal net() {
        return credit.subtract(debit);
    }

    public BigDecimal volume() {
        return credit.add(debit);
    }
}
