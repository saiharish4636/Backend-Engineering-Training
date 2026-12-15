package com.training;

import com.training.console.ConsoleApp;
import com.training.repository.CustomerRepository;
import com.training.repository.TransactionRepository;
import com.training.service.CustomerService;
import com.training.service.ReportService;
import com.training.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleAppTest {
    private static final String REGISTER = "1\n101\nAna Rao\nana@example.com\n0123456789\n";
    private static final String ADD = "4\n1\n101\n";

    private String run(String lines) {
        CustomerService customers = new CustomerService(new CustomerRepository());
        TransactionService transactions = new TransactionService(new TransactionRepository(), customers);
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (Scanner scanner = new Scanner(lines);
             PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            new ConsoleApp(scanner, out, customers, transactions, new ReportService(transactions)).run();
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void acceptsMixedCaseTypeAndBlankDescription() {
        String output = run(REGISTER + ADD + "12.5\ndEbIt\n2025-01-01\n\n5\n11\n101\n0\n");
        assertTrue(output.contains("Customer 101 registered."));
        assertTrue(output.contains("Transaction 1 recorded."));
        assertTrue(output.contains("2025-01-01  DEBIT"));
        assertTrue(output.contains("Net amount         INR -12.50"));
        assertFalse(output.contains("Error:"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "  ", "foo", "12.5", "2147483648", "-1", "17"})
    void invalidChoiceReturnsToMenu(String choice) {
        String output = run(choice + "\n2\n0\n");
        assertTrue(output.contains("Error:"));
        assertTrue(output.contains("No customers found."));
        assertTrue(output.contains("Goodbye."));
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "1E9", "1,000", ""})
    void rejectsMalformedMoney(String input) {
        String output = run(REGISTER + ADD + input + "\n5\n0\n");
        assertTrue(output.contains("Error: Enter an amount"));
        assertTrue(output.contains("No transactions found."));
    }

    @Test
    void invalidTypeDateAndAmountReturnToMenuWithoutSaving() {
        String output = run(REGISTER + ADD + "1\nrefund\n" + ADD + "1\ncredit\n2025-02-29\n"
                + ADD + "0\nDEBIT\n2024-01-01\n\n10\n0\n");
        assertTrue(output.contains("must be CREDIT or DEBIT"));
        assertTrue(output.contains("Invalid date"));
        assertTrue(output.contains("must be greater than zero"));
        assertTrue(output.contains("Transactions       0"));
    }

    @Test
    void handlesDuplicatesAndMissingRecords() {
        String output = run(REGISTER + "1\n101\n4\n1\n999\n7\n8\n0\n");
        assertTrue(output.contains("Customer ID 101 already exists."));
        assertTrue(output.contains("Customer with ID 999 does not exist."));
        assertTrue(output.contains("No transaction with ID 8."));
    }

    @Test
    void endOfInputDuringRegistrationExitsGracefully() {
        String output = run("1\n1\nAna\n");
        assertTrue(output.contains("Input ended. Goodbye."));
        assertFalse(output.contains("registered."));
    }
}
