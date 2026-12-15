package com.training.service;

import com.training.model.Transaction;
import com.training.model.TransactionType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class ReportService {
    private final TransactionService transactions;

    public ReportService(TransactionService transactions) {
        this.transactions = transactions;
    }

    public record Summary(long count, BigDecimal credit, BigDecimal debit, BigDecimal highest) {
        public BigDecimal net() {
            return credit.subtract(debit);
        }

        public BigDecimal volume() {
            return credit.add(debit);
        }

        public BigDecimal average() {
            return count == 0 ? BigDecimal.ZERO
                    : volume().divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
        }
    }

    private BigDecimal total(List<Transaction> entries, TransactionType type) {
        return entries.stream()
                .filter(t -> t.type() == type)
                .map(Transaction::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Summary summarize(List<Transaction> entries) {
        BigDecimal highest = entries.stream().map(Transaction::amount)
                .max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        return new Summary(entries.size(), total(entries, TransactionType.CREDIT),
                total(entries, TransactionType.DEBIT), highest);
    }

    public Summary getOverallSummary() {
        return summarize(transactions.getAllTransactions());
    }

    public Summary getCustomerSummary(int customerId) {
        return summarize(transactions.getTransactionsByCustomerId(customerId));
    }

    public BigDecimal calculateTotalCredit() {
        return total(transactions.getAllTransactions(), TransactionType.CREDIT);
    }

    public BigDecimal calculateTotalDebit() {
        return total(transactions.getAllTransactions(), TransactionType.DEBIT);
    }

    public BigDecimal calculateNetAmount() {
        return getOverallSummary().net();
    }

    public BigDecimal calculateTotalVolume() {
        return getOverallSummary().volume();
    }

    public long getTransactionCount() {
        return transactions.getAllTransactions().stream().count();
    }
}
