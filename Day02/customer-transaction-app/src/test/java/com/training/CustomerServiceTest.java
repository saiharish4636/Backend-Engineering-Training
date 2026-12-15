package com.training;

import com.training.exception.CustomerNotFoundException;
import com.training.exception.DuplicateCustomerException;
import com.training.model.Customer;
import com.training.repository.CustomerRepository;
import com.training.service.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CustomerServiceTest {
    private CustomerService customers;
    private final Customer ana = new Customer(1, "Ana Rao", "ana+home@example.co.in", "0123456789");

    @BeforeEach
    void setUp() {
        customers = new CustomerService(new CustomerRepository());
    }

    @Test
    void emptyDirectoryHasNoMatches() {
        assertTrue(customers.getAllCustomers().isEmpty());
        assertFalse(customers.findCustomerById(1).isPresent());
        assertEquals(0, customers.getCustomerCount());
    }

    @Test
    void registrationPreservesCustomerDetails() {
        customers.addCustomer(ana);
        Customer found = customers.findCustomerById(1).orElseThrow();
        assertNotNull(found);
        assertEquals("Ana Rao", found.getName());
        assertEquals("0123456789", found.getPhone());
        assertEquals("ana+home@example.co.in", found.getEmail());
        assertEquals(1, customers.getCustomerCount());
    }

    @Test
    void duplicateCannotOverwriteOriginal() {
        customers.addCustomer(ana);
        assertThrows(DuplicateCustomerException.class, () -> customers.addCustomer(
                new Customer(1, "Another", "other@example.com", "9999999999")));
        assertEquals(List.of(ana), customers.getAllCustomers());
    }

    private void reject(Customer invalid) {
        assertThrows(IllegalArgumentException.class, () -> customers.addCustomer(invalid));
        assertTrue(customers.getAllCustomers().isEmpty());
    }

    @Test
    void rejectsNullCustomer() {
        reject(null);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejectsInvalidId(int id) {
        reject(new Customer(id, ana.getName(), ana.getEmail(), ana.getPhone()));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "\t"})
    void rejectsMissingName(String name) {
        reject(new Customer(1, name, ana.getEmail(), ana.getPhone()));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"ana", "a@x", "a b@x.com", "a@@x.com", "a@-x.com", "a..b@x.in", "@x.in"})
    void rejectsInvalidEmail(String email) {
        reject(new Customer(1, ana.getName(), email, ana.getPhone()));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"123456789", "12345678901", "123456789x", "12345 6789"})
    void rejectsInvalidPhone(String phone) {
        reject(new Customer(1, ana.getName(), ana.getEmail(), phone));
    }

    @Test
    void searchIsCaseInsensitiveAndResultsAreSortedById() {
        Customer sam = new Customer(2, "Sam Rao", "sam@example.com", "1111111111");
        customers.addCustomer(sam);
        customers.addCustomer(ana);
        assertEquals(List.of(ana, sam), customers.searchByName(" rAO "));
        assertEquals(List.of(sam), customers.searchByName("sam"));
        assertTrue(customers.searchByName("Ali").isEmpty());
        assertThrows(IllegalArgumentException.class, () -> customers.searchByName(" "));
    }

    @Test
    void updateRequiresExistingIdAndValidDetails() {
        Customer updated = new Customer(1, "Ana Singh", ana.getEmail(), ana.getPhone());
        assertThrows(CustomerNotFoundException.class, () -> customers.updateCustomer(updated));
        customers.addCustomer(ana);
        List<Customer> snapshot = customers.getAllCustomers();
        assertThrows(IllegalArgumentException.class, () -> customers.updateCustomer(
                new Customer(1, "Ana", "invalid", ana.getPhone())));
        assertSame(ana, customers.requireCustomer(1));
        customers.updateCustomer(updated);
        assertEquals(List.of(updated), customers.getAllCustomers());
        assertEquals(List.of(ana), snapshot);
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
    }
}
