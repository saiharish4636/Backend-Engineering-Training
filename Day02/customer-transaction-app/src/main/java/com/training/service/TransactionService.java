package com.training.service;

import com.training.model.Transaction;
import com.training.model.TransactionType;
import com.training.repository.Repository;
import com.training.util.InputValidator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class TransactionService {
    private final Repository<Transaction, Integer> transactions;
    private final CustomerService customers;

    public TransactionService(Repository<Transaction, Integer> transactions, CustomerService customers) {
        this.transactions = transactions;
        this.customers = customers;
    }

    public void addTransaction(Transaction transaction) {
        InputValidator.validateTransaction(transaction);
        customers.requireCustomer(transaction.customerId());
        transactions.save(transaction);
    }

    public List<Transaction> getAllTransactions() {
        return transactions.findAll();
    }

    public Optional<Transaction> findTransactionById(int id) {
        return transactions.findById(id);
    }

    public List<Transaction> getTransactionsByCustomerId(int customerId) {
        customers.requireCustomer(customerId);
        return transactions.findAll().stream().filter(t -> t.customerId() == customerId).toList();
    }

    public List<Transaction> filterByType(TransactionType type) {
        if (type == null) {
            throw new IllegalArgumentException("Choose CREDIT or DEBIT.");
        }
        return transactions.findAll().stream().filter(t -> t.type() == type).toList();
    }

    public List<Transaction> filterByAmount(BigDecimal threshold) {
        if (threshold == null || threshold.signum() < 0 || threshold.scale() > 2) {
            throw new IllegalArgumentException("Use a nonnegative threshold with at most two decimals.");
        }
        return transactions.findAll().stream()
                .filter(t -> t.amount().compareTo(threshold) > 0)
                .toList();
    }

    public List<Transaction> filterByDateRange(LocalDate from, LocalDate to) {
        if (from == null || to == null || from.isAfter(to)) {
            throw new IllegalArgumentException("Enter a valid start date on or before the end date.");
        }
        return transactions.findAll().stream()
                .filter(t -> !t.date().isBefore(from) && !t.date().isAfter(to))
                .toList();
    }

    public List<Transaction> sortByAmount() {
        return transactions.findAll().stream().sorted(Comparator.comparing(Transaction::amount)).toList();
    }

    public List<Transaction> sortByDate() {
        return transactions.findAll().stream().sorted(Comparator.comparing(Transaction::date)).toList();
    }
}
