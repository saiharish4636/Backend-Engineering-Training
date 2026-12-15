package com.training.console;

import com.training.model.TransactionType;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Scanner;

final class ConsoleInput {
    private final Scanner scanner;
    private final PrintStream out;

    ConsoleInput(Scanner scanner, PrintStream out) {
        this.scanner = scanner;
        this.out = out;
    }

    String line(String prompt) {
        out.print(prompt + ": ");
        out.flush();
        return scanner.nextLine().strip();
    }

    int integer(String prompt) {
        try {
            return Integer.parseInt(line(prompt));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a whole number for " + prompt + ".", e);
        }
    }

    BigDecimal amount(String prompt) {
        String value = line(prompt);
        if (!value.matches("[+-]?(?:[0-9]+(?:\\.[0-9]+)?|\\.[0-9]+)")) {
            throw new IllegalArgumentException("Enter an amount such as 125.50, without commas or symbols.");
        }
        return new BigDecimal(value);
    }

    LocalDate date(String prompt) {
        return LocalDate.parse(line(prompt + " (YYYY-MM-DD)"));
    }

    TransactionType type() {
        String value = line("Type (CREDIT/DEBIT)").toUpperCase(Locale.ROOT);
        try {
            return TransactionType.valueOf(value);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Transaction type must be CREDIT or DEBIT.", e);
        }
    }
}
