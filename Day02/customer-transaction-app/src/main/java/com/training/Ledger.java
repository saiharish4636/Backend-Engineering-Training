package com.training;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class Ledger {
    private final Map<Integer, Customer> customers = new HashMap<>();
    private final List<Transaction> transactions = new ArrayList<>();
    private final Set<Integer> transactionIds = new HashSet<>();

    public void register(int id, String name) {
        if (customers.containsKey(id)) {
            throw new IllegalArgumentException("Customer ID " + id + " already exists.");
        }
        customers.put(id, new Customer(id, name));
    }

    public List<Customer> getCustomers() {
        return List.copyOf(customers.values());
    }

    public Optional<Customer> findCustomer(int id) {
        return Optional.ofNullable(customers.get(id));
    }

    public Customer requireCustomer(int id) {
        return findCustomer(id).orElseThrow(
                () -> new IllegalArgumentException("Customer " + id + " is not registered."));
    }

    public void record(int customerId, int transactionId, LocalDate date, String type, BigDecimal amount) {
        requireCustomer(customerId);
        Transaction transaction;
        if ("CREDIT".equalsIgnoreCase(type)) {
            transaction = new Credit(transactionId, customerId, amount, date);
        } else if ("DEBIT".equalsIgnoreCase(type)) {
            transaction = new Debit(transactionId, customerId, amount, date);
        } else {
            throw new IllegalArgumentException("Choose CREDIT or DEBIT.");
        }

        // Reserve the ID only after all fields have passed validation.
        if (!transactionIds.add(transactionId)) {
            throw new IllegalArgumentException("Transaction ID " + transactionId + " already exists.");
        }
        transactions.add(transaction);
    }

    public List<Transaction> history(int customerId) {
        requireCustomer(customerId);
        return transactions.stream()
                .filter(transaction -> transaction.getCustomerId() == customerId)
                .toList();
    }

    public Summary summary() {
        return Summary.from(transactions);
    }
}
