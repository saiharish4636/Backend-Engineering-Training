package com.training;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SummaryTest {
    private final LocalDate today = LocalDate.now();

    @Test
    void creditAndDebitApplyTheSameAmountDifferently() {
        Transaction credit = new Credit(1, 101, BigDecimal.TEN, today);
        Transaction debit = new Debit(2, 101, BigDecimal.TEN, today);

        assertEquals(new BigDecimal("10.00"), credit.getAmount());
        assertEquals(new BigDecimal("10.00"), debit.getAmount());
        assertEquals(new BigDecimal("10.00"), credit.signedAmount());
        assertEquals(new BigDecimal("-10.00"), debit.signedAmount());
    }

    @Test
    void emptySummaryHasZeroTotals() {
        Summary summary = new Ledger().summary();
        BigDecimal zero = new BigDecimal("0.00");
        assertEquals(0, summary.count());
        assertEquals(zero, summary.credit());
        assertEquals(zero, summary.debit());
        assertEquals(zero, summary.net());
        assertEquals(zero, summary.volume());
    }

    @Test
    void matchesTheFourTransactionExample() {
        Ledger ledger = new Ledger();
        ledger.register(101, "Ana");
        ledger.record(101, 1, today, "CREDIT", new BigDecimal("5000"));
        ledger.record(101, 2, today, "DEBIT", new BigDecimal("1200"));
        ledger.record(101, 3, today, "CREDIT", new BigDecimal("3000"));
        ledger.record(101, 4, today, "DEBIT", new BigDecimal("800"));

        Summary summary = ledger.summary();
        assertEquals(4, summary.count());
        assertEquals(new BigDecimal("8000.00"), summary.credit());
        assertEquals(new BigDecimal("2000.00"), summary.debit());
        assertEquals(new BigDecimal("6000.00"), summary.net());
        assertEquals(new BigDecimal("10000.00"), summary.volume());
    }

    @Test
    void usesExactDecimalsAndAllowsANegativeNet() {
        Ledger ledger = new Ledger();
        ledger.register(101, "Ana");
        ledger.record(101, 1, today, "CREDIT", new BigDecimal("0.10"));
        ledger.record(101, 2, today, "CREDIT", new BigDecimal("0.20"));
        ledger.record(101, 3, today, "DEBIT", new BigDecimal("0.55"));

        assertEquals(new BigDecimal("0.30"), ledger.summary().credit());
        assertEquals(new BigDecimal("-0.25"), ledger.summary().net());
        assertEquals(new BigDecimal("0.85"), ledger.summary().volume());
    }
}
