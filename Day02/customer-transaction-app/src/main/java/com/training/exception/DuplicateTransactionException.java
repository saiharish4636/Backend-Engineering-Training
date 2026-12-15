package com.training.exception;

public class DuplicateTransactionException extends RuntimeException {
    public DuplicateTransactionException(int id) {
        super("Transaction ID " + id + " already exists.");
    }
}
