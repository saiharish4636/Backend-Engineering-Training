package com.training.console;

import com.training.exception.CustomerNotFoundException;
import com.training.exception.DuplicateCustomerException;
import com.training.exception.DuplicateTransactionException;
import com.training.exception.InvalidTransactionException;
import com.training.model.Customer;
import com.training.model.Transaction;
import com.training.service.CustomerService;
import com.training.service.ReportService;
import com.training.service.TransactionService;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class ConsoleApp {
    private static final String MENU = """

            =========================================================
                      CUSTOMER TRANSACTION MANAGEMENT SYSTEM
            =========================================================
             CUSTOMER MANAGEMENT
              1. Add Customer               2. View All Customers
              3. Search Customer by ID

             TRANSACTION MANAGEMENT
              4. Add Transaction            5. View All Transactions
              6. View Customer Transactions 7. Search Transaction by ID
              8. Filter by Type             9. Filter by Amount

             REPORTS
             10. View Overall Summary      11. View Customer Summary

             MORE OPTIONS
             12. Search Customers by Name  13. Update Customer
             14. Filter by Date Range      15. Sort by Amount
             16. Sort by Date

              0. Exit
            ---------------------------------------------------------
            """;

    private final ConsoleInput input;
    private final PrintStream out;
    private final CustomerService customers;
    private final TransactionService transactions;
    private final ReportService reports;

    public ConsoleApp(Scanner scanner, PrintStream out, CustomerService customers,
                      TransactionService transactions, ReportService reports) {
        this.input = new ConsoleInput(scanner, out);
        this.out = out;
        this.customers = customers;
        this.transactions = transactions;
        this.reports = reports;
    }

    public void run() {
        while (true) {
            out.print(MENU);
            try {
                int choice = input.integer("Enter your choice");
                if (choice == 0) {
                    out.println("Goodbye.");
                    return;
                }
                handle(choice);
            } catch (DateTimeParseException e) {
                out.println("Error: Invalid date. Please use YYYY-MM-DD format.");
            } catch (IllegalArgumentException | CustomerNotFoundException | DuplicateCustomerException
                     | DuplicateTransactionException | InvalidTransactionException e) {
                out.println("Error: " + e.getMessage());
            } catch (NoSuchElementException e) {
                out.println("\nInput ended. Goodbye.");
                return;
            }
        }
    }

    private void handle(int choice) {
        switch (choice) {
            case 1 -> saveCustomer(false);
            case 2 -> showCustomers(customers.getAllCustomers());
            case 3 -> showCustomers(List.of(customers.requireCustomer(input.integer("Customer ID"))));
            case 4 -> addTransaction();
            case 5 -> showTransactions(transactions.getAllTransactions());
            case 6 -> showTransactions(transactions.getTransactionsByCustomerId(input.integer("Customer ID")));
            case 7 -> {
                int id = input.integer("Transaction ID");
                transactions.findTransactionById(id).ifPresentOrElse(
                        transaction -> showTransactions(List.of(transaction)),
                        () -> out.println("No transaction with ID " + id + "."));
            }
            case 8 -> showTransactions(transactions.filterByType(input.type()));
            case 9 -> showTransactions(transactions.filterByAmount(input.amount("Amount above (INR)")));
            case 10 -> {
                out.println("\nOVERALL SUMMARY");
                out.println("Customers          " + customers.getCustomerCount());
                showSummary(reports.getOverallSummary());
            }
            case 11 -> {
                int id = input.integer("Customer ID");
                ReportService.Summary summary = reports.getCustomerSummary(id);
                out.println("\nCUSTOMER SUMMARY - ID " + id);
                showSummary(summary);
            }
            case 12 -> showCustomers(customers.searchByName(input.line("Name contains")));
            case 13 -> saveCustomer(true);
            case 14 -> showTransactions(transactions.filterByDateRange(
                    input.date("Start date"), input.date("End date")));
            case 15 -> showTransactions(transactions.sortByAmount());
            case 16 -> showTransactions(transactions.sortByDate());
            default -> out.println("Error: Invalid menu choice. Choose 0 to 16.");
        }
    }

    private void saveCustomer(boolean update) {
        int id = input.integer("Customer ID");
        if (update) {
            out.println("Replacing details for " + customers.requireCustomer(id));
        } else {
            customers.findCustomerById(id).ifPresent(existing -> {
                throw new DuplicateCustomerException(existing.getId());
            });
        }
        Customer customer = new Customer(id, input.line("Name"), input.line("Email"), input.line("Phone"));
        if (update) {
            customers.updateCustomer(customer);
            out.println("Customer " + id + " updated.");
        } else {
            customers.addCustomer(customer);
            out.println("Customer " + id + " registered.");
        }
    }

    private void addTransaction() {
        int id = input.integer("Transaction ID");
        if (transactions.findTransactionById(id).isPresent()) {
            throw new DuplicateTransactionException(id);
        }
        int customerId = input.integer("Customer ID");
        customers.requireCustomer(customerId);
        Transaction transaction = new Transaction(id, customerId, input.amount("Amount (INR)"),
                input.type(), input.date("Transaction date"), input.line("Description (optional)"));
        transactions.addTransaction(transaction);
        out.println("Transaction " + id + " recorded.");
    }

    private void showCustomers(List<Customer> rows) {
        if (rows.isEmpty()) {
            out.println("No customers found.");
            return;
        }
        String format = "%-10s  %-22s  %-10s  %s%n";
        out.printf(format, "ID", "NAME", "PHONE", "EMAIL");
        for (Customer c : rows) {
            out.printf(format, c.getId(), c.getName(), c.getPhone(), c.getEmail());
        }
    }

    private void showTransactions(List<Transaction> rows) {
        if (rows.isEmpty()) {
            out.println("No transactions found.");
            return;
        }
        String format = "%-10s  %-10s  %-10s  %-6s  %15s  %s%n";
        out.printf(format, "ID", "CUSTOMER", "DATE", "TYPE", "AMOUNT (INR)", "DESCRIPTION");
        for (Transaction t : rows) {
            String description = t.description() == null || t.description().isBlank() ? "-" : t.description();
            out.printf(format, t.id(), t.customerId(), t.date(), t.type(), money(t.amount()), description);
        }
    }

    private void showSummary(ReportService.Summary summary) {
        out.println("Transactions       " + summary.count());
        out.println("Total credit       INR " + money(summary.credit()));
        out.println("Total debit        INR " + money(summary.debit()));
        out.println("Net amount         INR " + money(summary.net()));
        out.println("Total volume       INR " + money(summary.volume()));
        out.println("Highest amount     INR " + money(summary.highest()));
        out.println("Average amount     INR " + money(summary.average()));
    }

    private String money(BigDecimal value) {
        return value.setScale(2).toPlainString();
    }
}
