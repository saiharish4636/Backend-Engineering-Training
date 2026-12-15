package com.training;

import com.training.exception.CustomerNotFoundException;
import com.training.exception.DuplicateTransactionException;
import com.training.exception.InvalidTransactionException;
import com.training.model.Customer;
import com.training.model.Transaction;
import com.training.model.TransactionType;
import com.training.repository.CustomerRepository;
import com.training.repository.TransactionRepository;
import com.training.service.CustomerService;
import com.training.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static com.training.model.TransactionType.CREDIT;
import static com.training.model.TransactionType.DEBIT;
import static org.junit.jupiter.api.Assertions.*;

class TransactionServiceTest {
    private TransactionService transactions;
    private final LocalDate today = LocalDate.now();
    private final Transaction first = new Transaction(1, 1, new BigDecimal("10.00"), CREDIT, today, null);
    private final Transaction second = new Transaction(2, 2, new BigDecimal("5.50"), DEBIT, today.minusDays(2), "");
    private final Transaction third = new Transaction(3, 1, new BigDecimal("20"), DEBIT, today.minusDays(1), "Food");

    @BeforeEach
    void setUp() {
        CustomerService customers = new CustomerService(new CustomerRepository());
        customers.addCustomer(new Customer(1, "Ana", "ana@example.com", "0123456789"));
        customers.addCustomer(new Customer(2, "Sam", "sam@example.com", "1234567890"));
        transactions = new TransactionService(new TransactionRepository(), customers);
    }

    @ParameterizedTest
    @EnumSource(TransactionType.class)
    void recordsBothTypesAsPositiveAndFindsById(TransactionType type) {
        Transaction entry = new Transaction(4, 1, BigDecimal.ONE, type, today, null);
        transactions.addTransaction(entry);
        assertEquals(entry, transactions.findTransactionById(4).orElseThrow());
        assertTrue(transactions.findTransactionById(99).isEmpty());
        assertEquals(List.of(entry), transactions.getAllTransactions());
    }

    @Test
    void duplicateIdIsRejectedEvenAcrossCustomers() {
        transactions.addTransaction(first);
        Transaction duplicate = new Transaction(1, 2, BigDecimal.ONE, DEBIT, today, "duplicate");
        assertThrows(DuplicateTransactionException.class, () -> transactions.addTransaction(duplicate));
        assertEquals(List.of(first), transactions.getAllTransactions());
    }

    private void reject(Transaction invalid) {
        transactions.addTransaction(first);
        assertThrows(InvalidTransactionException.class, () -> transactions.addTransaction(invalid));
        assertEquals(List.of(first), transactions.getAllTransactions());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -10})
    void rejectsInvalidTransactionId(int id) {
        reject(new Transaction(id, 1, BigDecimal.ONE, CREDIT, today, ""));
    }

    @Test
    void rejectsInvalidCustomerId() {
        reject(new Transaction(2, 0, BigDecimal.ONE, CREDIT, today, ""));
    }

    @Test
    void rejectsUnknownCustomerButAllowsEmptyHistory() {
        assertTrue(transactions.getTransactionsByCustomerId(1).isEmpty());
        Transaction unknown = new Transaction(2, 99, BigDecimal.ONE, CREDIT, today, "");
        assertThrows(CustomerNotFoundException.class, () -> transactions.addTransaction(unknown));
        assertThrows(CustomerNotFoundException.class, () -> transactions.getTransactionsByCustomerId(99));
        assertTrue(transactions.getAllTransactions().isEmpty());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"-1", "0", "0.00", "0.001", "1.230"})
    void rejectsMissingNonPositiveOrOverPreciseAmount(String value) {
        BigDecimal amount = value == null ? null : new BigDecimal(value);
        reject(new Transaction(2, 1, amount, CREDIT, today, ""));
    }

    @Test
    void rejectsNullTransaction() {
        reject(null);
    }

    @Test
    void rejectsNullType() {
        reject(new Transaction(2, 1, BigDecimal.ONE, null, today, ""));
    }

    @Test
    void rejectsMissingDate() {
        reject(new Transaction(2, 1, BigDecimal.ONE, CREDIT, null, ""));
    }

    @Test
    void rejectsFutureDate() {
        reject(new Transaction(2, 1, BigDecimal.ONE, CREDIT, today.plusDays(1), ""));
    }

    private void addThree() {
        transactions.addTransaction(first);
        transactions.addTransaction(second);
        transactions.addTransaction(third);
    }

    @Test
    void filtersByOwnerAndTypeInInsertionOrder() {
        addThree();
        assertEquals(List.of(first, third), transactions.getTransactionsByCustomerId(1));
        assertEquals(List.of(second, third), transactions.filterByType(DEBIT));
        assertEquals(List.of(first), transactions.filterByType(CREDIT));
        assertThrows(IllegalArgumentException.class, () -> transactions.filterByType(null));
    }

    @Test
    void thresholdIsStrictRegardlessOfScale() {
        addThree();
        assertEquals(List.of(third), transactions.filterByAmount(BigDecimal.TEN));
        assertTrue(transactions.filterByAmount(new BigDecimal("20.00")).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> transactions.filterByAmount(null));
        assertThrows(IllegalArgumentException.class, () -> transactions.filterByAmount(new BigDecimal("-1")));
    }

    @Test
    void includesBothDateEndpoints() {
        addThree();
        assertEquals(List.of(second, third), transactions.filterByDateRange(second.date(), third.date()));
        assertThrows(IllegalArgumentException.class, () -> transactions.filterByDateRange(today, second.date()));
    }

    @Test
    void sortingAndSnapshotsCannotChangeStorage() {
        addThree();
        assertEquals(List.of(second, first, third), transactions.sortByAmount());
        assertEquals(List.of(second, third, first), transactions.sortByDate());
        assertThrows(UnsupportedOperationException.class, () -> transactions.getAllTransactions().clear());
        assertEquals(List.of(first, second, third), transactions.getAllTransactions());
    }
}
