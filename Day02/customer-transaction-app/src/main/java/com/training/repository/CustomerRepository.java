package com.training.repository;

import com.training.exception.CustomerNotFoundException;
import com.training.exception.DuplicateCustomerException;
import com.training.model.Customer;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public class CustomerRepository implements Repository<Customer, Integer> {
    private final HashMap<Integer, Customer> customers = new HashMap<>();

    @Override
    public void save(Customer customer) {
        if (customers.putIfAbsent(customer.getId(), customer) != null) {
            throw new DuplicateCustomerException(customer.getId());
        }
    }

    public void update(Customer customer) {
        if (customers.replace(customer.getId(), customer) == null) {
            throw new CustomerNotFoundException(customer.getId());
        }
    }

    @Override
    public Optional<Customer> findById(Integer id) {
        return Optional.ofNullable(customers.get(id));
    }

    @Override
    public List<Customer> findAll() {
        return List.copyOf(customers.values());
    }

    @Override
    public boolean existsById(Integer id) {
        return customers.containsKey(id);
    }
}
