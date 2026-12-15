package com.training.exception;

public class DuplicateCustomerException extends RuntimeException {
    public DuplicateCustomerException(int id) {
        super("Customer ID " + id + " already exists.");
    }
}
