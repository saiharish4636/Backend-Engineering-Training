package com.training.service;

import com.training.exception.CustomerNotFoundException;
import com.training.model.Customer;
import com.training.repository.CustomerRepository;
import com.training.util.InputValidator;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class CustomerService {
    private final CustomerRepository customers;

    public CustomerService(CustomerRepository customers) {
        this.customers = customers;
    }

    public void addCustomer(Customer customer) {
        InputValidator.validateCustomer(customer);
        customers.save(customer);
    }

    public void updateCustomer(Customer customer) {
        InputValidator.validateCustomer(customer);
        customers.update(customer);
    }

    public List<Customer> getAllCustomers() {
        return customers.findAll().stream().sorted(Comparator.comparingInt(Customer::getId)).toList();
    }

    public Optional<Customer> findCustomerById(int id) {
        return customers.findById(id);
    }

    public Customer requireCustomer(int id) {
        return findCustomerById(id).orElseThrow(() -> new CustomerNotFoundException(id));
    }

    public List<Customer> searchByName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Enter part of a customer name.");
        }
        String query = name.strip().toLowerCase(Locale.ROOT);
        return getAllCustomers().stream()
                .filter(customer -> customer.getName().toLowerCase(Locale.ROOT).contains(query))
                .toList();
    }

    public int getCustomerCount() {
        return customers.findAll().size();
    }
}
