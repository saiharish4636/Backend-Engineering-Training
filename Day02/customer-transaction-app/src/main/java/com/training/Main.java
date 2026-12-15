package com.training;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {
    private final Ledger ledger = new Ledger();
    private final Scanner input;
    private final PrintStream out;

    Main(Scanner input, PrintStream out) {
        this.input = input;
        this.out = out;
    }

    public static void main(String[] args) {
        try (Scanner input = new Scanner(System.in)) {
            new Main(input, System.out).run();
        }
    }

    void run() {
        while (true) {
            out.println("""

                    Customer Transaction Management
                    -------------------------------
                    1. Register customer
                    2. List customers
                    3. Add credit or debit
                    4. View customer history
                    5. View overall summary
                    0. Exit""");
            try {
                switch (read("Choice")) {
                    case "1" -> registerCustomer();
                    case "2" -> listCustomers();
                    case "3" -> addTransaction();
                    case "4" -> showHistory();
                    case "5" -> printSummary(ledger.summary());
                    case "0" -> {
                        out.println("Goodbye.");
                        return;
                    }
                    default -> out.println("Choose a number from 0 to 5.");
                }
            } catch (DateTimeParseException e) {
                out.println("Error: Enter a valid date in YYYY-MM-DD format.");
            } catch (IllegalArgumentException e) {
                out.println("Error: " + e.getMessage());
            } catch (NoSuchElementException e) {
                out.println("Input ended. Goodbye.");
                return;
            }
        }
    }

    private String read(String prompt) {
        out.print(prompt + ": ");
        out.flush();
        return input.nextLine().strip();
    }

    private int readId(String prompt) {
        try {
            return Integer.parseInt(read(prompt));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a whole number for " + prompt + ".", e);
        }
    }

    private void registerCustomer() {
        int id = readId("Customer ID");
        ledger.register(id, read("Name"));
        out.println("Customer " + id + " registered.");
    }

    private void listCustomers() {
        List<Customer> customers = ledger.getCustomers();
        if (customers.isEmpty()) {
            out.println("No customers registered.");
        }
        for (Customer customer : customers) {
            out.println(customer);
        }
    }

    private void addTransaction() {
        int customerId = readId("Customer ID");
        Customer customer = ledger.requireCustomer(customerId);
        out.println("Customer: " + customer.getName());
        int transactionId = readId("Transaction ID");
        LocalDate date = LocalDate.parse(read("Transaction date (YYYY-MM-DD)"));
        String type = read("Type (CREDIT/DEBIT)");
        String amount = read("Amount (INR)");
        if (!amount.matches("[+-]?[0-9]+(\\.[0-9]+)?")) {
            throw new IllegalArgumentException("Enter a numeric amount without currency symbols or commas.");
        }
        ledger.record(customerId, transactionId, date, type, new BigDecimal(amount));
        out.println("Transaction recorded. ID: " + transactionId);
    }

    private void showHistory() {
        int id = readId("Customer ID");
        List<Transaction> history = ledger.history(id);
        if (history.isEmpty()) {
            out.println("No transactions for customer " + id + ".");
            return;
        }
        out.println("History for " + ledger.requireCustomer(id));
        for (Transaction transaction : history) {
            out.println(transaction);
        }
        printSummary(Summary.from(history));
    }

    private void printSummary(Summary summary) {
        out.println("Transactions: " + summary.count());
        out.println("Credit: INR " + summary.credit());
        out.println("Debit:  INR " + summary.debit());
        out.println("Net:    INR " + summary.net());
        out.println("Volume: INR " + summary.volume());
    }
}
