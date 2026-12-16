package com.training.customer.repository;

import com.training.customer.model.Customer;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class CustomerRepository {
    private final Map<Long, Customer> customers = new HashMap<>();
    private long nextId = 1;

    public synchronized List<Customer> findAll() {
        return List.copyOf(customers.values());
    }

    public synchronized Customer findById(Long id) {
        return customers.get(id);
    }

    public synchronized Customer create(String name, String email) {
        Customer customer = new Customer(nextId++, name, email);
        customers.put(customer.id(), customer);
        return customer;
    }

    public synchronized boolean update(Customer customer) {
        return customers.replace(customer.id(), customer) != null;
    }

    public synchronized boolean delete(Long id) {
        return customers.remove(id) != null;
    }
}
