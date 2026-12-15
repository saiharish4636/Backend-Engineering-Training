package com.training.util;

import com.training.exception.InvalidTransactionException;
import com.training.model.Customer;
import com.training.model.Transaction;

import java.time.LocalDate;
import java.util.regex.Pattern;

public final class InputValidator {
    private static final String LABEL = "[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?";
    private static final Pattern EMAIL = Pattern.compile(
            "[A-Za-z0-9_+%-]+(?:\\.[A-Za-z0-9_+%-]+)*@(?:" + LABEL + "\\.)+[A-Za-z]{2,}");

    private InputValidator() {
    }

    public static void validateCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer is required.");
        }
        if (customer.getId() <= 0) {
            throw new IllegalArgumentException("Customer ID must be positive.");
        }
        if (customer.getName() == null || customer.getName().isBlank()) {
            throw new IllegalArgumentException("Customer name is required.");
        }
        if (customer.getEmail() == null || !EMAIL.matcher(customer.getEmail()).matches()) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
        if (customer.getPhone() == null || !customer.getPhone().matches("[0-9]{10}")) {
            throw new IllegalArgumentException("Phone number must contain exactly 10 digits.");
        }
    }

    public static void validateTransaction(Transaction transaction) {
        if (transaction == null) {
            throw new InvalidTransactionException("Transaction is required.");
        }
        if (transaction.id() <= 0) {
            throw new InvalidTransactionException("Transaction ID must be positive.");
        }
        if (transaction.customerId() <= 0) {
            throw new InvalidTransactionException("Customer ID must be positive.");
        }
        if (transaction.amount() == null || transaction.amount().signum() <= 0) {
            throw new InvalidTransactionException("Transaction amount must be greater than zero.");
        }
        if (transaction.amount().scale() > 2) {
            throw new InvalidTransactionException("Use at most two decimal places.");
        }
        if (transaction.type() == null) {
            throw new InvalidTransactionException("Transaction type must be CREDIT or DEBIT.");
        }
        if (transaction.date() == null || transaction.date().isAfter(LocalDate.now())) {
            throw new InvalidTransactionException("Enter a transaction date of today or earlier.");
        }
    }
}
