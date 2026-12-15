package com.training;

import com.training.exception.CustomerNotFoundException;
import com.training.model.Customer;
import com.training.model.Transaction;
import com.training.model.TransactionType;
import com.training.repository.CustomerRepository;
import com.training.repository.TransactionRepository;
import com.training.service.CustomerService;
import com.training.service.ReportService;
import com.training.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static com.training.model.TransactionType.CREDIT;
import static com.training.model.TransactionType.DEBIT;
import static org.junit.jupiter.api.Assertions.*;

class ReportServiceTest {
    private TransactionService transactions;
    private ReportService reports;

    @BeforeEach
    void setUp() {
        CustomerService customers = new CustomerService(new CustomerRepository());
        customers.addCustomer(new Customer(1, "Ana", "ana@example.org", "1234567890"));
        customers.addCustomer(new Customer(2, "Sam", "sam@example.org", "0123456789"));
        transactions = new TransactionService(new TransactionRepository(), customers);
        reports = new ReportService(transactions);
    }

    private void record(int id, int customer, String value, TransactionType type) {
        transactions.addTransaction(new Transaction(id, customer, new BigDecimal(value), type,
                LocalDate.now(), null));
    }

    @Test
    void matchesTrainingExample() {
        record(1, 1, "5000", CREDIT);
        record(2, 1, "1200", DEBIT);
        record(3, 2, "3000", CREDIT);
        record(4, 2, "800", DEBIT);
        assertEquals(new BigDecimal("8000"), reports.calculateTotalCredit());
        assertEquals(new BigDecimal("2000"), reports.calculateTotalDebit());
        assertEquals(new BigDecimal("6000"), reports.calculateNetAmount());
        assertEquals(new BigDecimal("10000"), reports.calculateTotalVolume());
        assertEquals(4, reports.getTransactionCount());
        assertEquals(new BigDecimal("5000"), reports.getOverallSummary().highest());
        assertEquals(new BigDecimal("2500.00"), reports.getOverallSummary().average());
    }

    @Test
    void customerSummaryExcludesOtherCustomers() {
        record(1, 1, "5.00", CREDIT);
        record(2, 1, "2.01", DEBIT);
        record(3, 2, "100", CREDIT);
        ReportService.Summary summary = reports.getCustomerSummary(1);
        assertEquals(2, summary.count());
        assertEquals(new BigDecimal("5.00"), summary.credit());
        assertEquals(new BigDecimal("2.01"), summary.debit());
        assertEquals(new BigDecimal("2.99"), summary.net());
        assertEquals(new BigDecimal("7.01"), summary.volume());
        assertEquals(new BigDecimal("5.00"), summary.highest());
        assertEquals(new BigDecimal("3.51"), summary.average());
    }

    @Test
    void emptyOverallReportHasZeroTotals() {
        assertEquals(0, reports.getTransactionCount());
        assertEquals(BigDecimal.ZERO, reports.calculateTotalCredit());
        assertEquals(BigDecimal.ZERO, reports.calculateTotalDebit());
        assertEquals(BigDecimal.ZERO, reports.calculateNetAmount());
        assertEquals(BigDecimal.ZERO, reports.calculateTotalVolume());
        assertEquals(BigDecimal.ZERO, reports.getOverallSummary().highest());
        assertEquals(BigDecimal.ZERO, reports.getOverallSummary().average());
    }

    @Test
    void emptyCustomerAndMissingCustomerAreDifferent() {
        record(1, 1, "1.23", CREDIT);
        assertEquals(new ReportService.Summary(0, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO),
                reports.getCustomerSummary(2));
        assertThrows(CustomerNotFoundException.class, () -> reports.getCustomerSummary(99));
    }

    @Test
    void addsDecimalValuesExactlyAndAllowsNegativeNet() {
        record(1, 1, "0.10", CREDIT);
        record(2, 1, "0.20", CREDIT);
        record(3, 1, "0.55", DEBIT);
        assertEquals(new BigDecimal("0.30"), reports.calculateTotalCredit());
        assertEquals(new BigDecimal("-0.25"), reports.calculateNetAmount());
        assertEquals(new BigDecimal("0.85"), reports.calculateTotalVolume());
    }
}
