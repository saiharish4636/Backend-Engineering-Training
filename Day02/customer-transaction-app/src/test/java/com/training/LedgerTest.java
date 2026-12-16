package com.training;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LedgerTest {
    private Ledger ledger;
    private final LocalDate today = LocalDate.now();

    @BeforeEach
    void setUp() {
        ledger = new Ledger();
        ledger.register(101, "Ana");
    }

    @Test
    void registerAndFindCustomer() {
        Customer customer = ledger.findCustomer(101).orElseThrow();
        assertEquals(101, customer.getId());
        assertEquals("Ana", customer.getName());
        assertEquals(List.of(customer), ledger.getCustomers());
        assertTrue(ledger.findCustomer(999).isEmpty());
    }

    @Test
    void duplicateIdKeepsOriginalCustomer() {
        assertThrows(IllegalArgumentException.class, () -> ledger.register(101, "Other"));
        assertEquals("Ana", ledger.requireCustomer(101).getName());
        assertEquals(1, ledger.getCustomers().size());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejectsInvalidCustomerId(int id) {
        assertThrows(IllegalArgumentException.class, () -> ledger.register(id, "Sam"));
        assertTrue(ledger.findCustomer(id).isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void rejectsMissingName(String name) {
        assertThrows(IllegalArgumentException.class, () -> ledger.register(102, name));
        assertTrue(ledger.findCustomer(102).isEmpty());
    }

    @Test
    void existingCustomerCanHaveNoHistory() {
        assertTrue(ledger.history(101).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> ledger.history(999));
        assertThrows(IllegalArgumentException.class, () -> ledger.record(999, 18, today, "CREDIT", BigDecimal.ONE));
        assertEquals(0, ledger.summary().count());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"0", "0.00", "-1", "0.001", "1.230"})
    void invalidAmountDoesNotChangeHistory(String value) {
        ledger.record(101, 37, today, "CREDIT", BigDecimal.TEN);
        BigDecimal amount = value == null ? null : new BigDecimal(value);
        assertThrows(IllegalArgumentException.class, () -> ledger.record(101, 38, today, "DEBIT", amount));
        assertEquals(1, ledger.history(101).size());
        assertEquals(new BigDecimal("10.00"), ledger.summary().net());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"refund", "cash"})
    void rejectsUnknownType(String type) {
        assertThrows(IllegalArgumentException.class, () -> ledger.record(101, 81, today, type, BigDecimal.ONE));
        assertEquals(0, ledger.summary().count());
    }

    @Test
    void historyKeepsOnlyThisCustomersTransactionsInEntryOrder() {
        ledger.register(102, "Sam");
        ledger.record(101, 1, today, "credit", new BigDecimal("5000"));
        ledger.record(102, 2, today, "credit", new BigDecimal("3000"));
        ledger.record(101, 3, today, "debit", new BigDecimal("1200"));

        List<Transaction> history = ledger.history(101);
        assertEquals(2, history.size());
        assertEquals(1, history.get(0).getId());
        assertEquals(3, history.get(1).getId());
        assertEquals(new BigDecimal("3800.00"), Summary.from(history).net());
        assertEquals(new BigDecimal("6800.00"), ledger.summary().net());
        assertThrows(UnsupportedOperationException.class, history::clear);
        assertThrows(UnsupportedOperationException.class, () -> ledger.getCustomers().clear());
    }

    @Test
    void keepsEnteredIdsAndDatesInEntryOrder() {
        LocalDate earlier = today.minusDays(7);
        ledger.record(101, 9108, today, "CREDIT", BigDecimal.TEN);
        ledger.record(101, 53, earlier, "DEBIT", BigDecimal.ONE);
        List<Transaction> history = ledger.history(101);
        assertEquals(9108, history.get(0).getId());
        assertEquals(53, history.get(1).getId());
        assertEquals(earlier, history.get(1).getDate());
    }

    @Test
    void duplicateTransactionIdAcrossCustomersCannotChangeEitherHistory() {
        ledger.register(102, "Sam");
        ledger.record(101, 72, today, "CREDIT", BigDecimal.TEN);
        assertThrows(IllegalArgumentException.class,
                () -> ledger.record(102, 72, today, "DEBIT", BigDecimal.ONE));
        assertTrue(ledger.history(102).isEmpty());
        assertEquals(1, ledger.history(101).size());
        assertEquals(new BigDecimal("10.00"), ledger.summary().net());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -47})
    void rejectsInvalidTransactionId(int id) {
        assertThrows(IllegalArgumentException.class,
                () -> ledger.record(101, id, today, "credit", BigDecimal.ONE));
        assertTrue(ledger.history(101).isEmpty());
    }

    @Test
    void missingAndFutureDatesDoNotReserveTheTransactionId() {
        assertThrows(IllegalArgumentException.class,
                () -> ledger.record(101, 83, null, "credit", BigDecimal.ONE));
        assertThrows(IllegalArgumentException.class,
                () -> ledger.record(101, 83, today.plusDays(1), "credit", BigDecimal.ONE));
        assertTrue(ledger.history(101).isEmpty());
        ledger.record(101, 83, today, "credit", BigDecimal.ONE);
        assertEquals(1, ledger.summary().count());
    }
}
