package com.training.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Transaction(int id, int customerId, BigDecimal amount,
                          TransactionType type, LocalDate date, String description) {
}
