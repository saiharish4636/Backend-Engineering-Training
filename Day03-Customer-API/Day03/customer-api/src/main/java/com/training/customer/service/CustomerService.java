package com.training.customer.service;

import com.training.customer.dto.CustomerRequest;
import com.training.customer.dto.CustomerResponse;
import com.training.customer.model.Customer;
import com.training.customer.repository.CustomerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CustomerService {
    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    public List<CustomerResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    public CustomerResponse findById(Long id) {
        Customer customer = repository.findById(id);
        if (customer == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return toResponse(customer);
    }

    public CustomerResponse create(CustomerRequest request) {
        validate(request);
        Customer customer = repository.create(request.name().strip(), request.email().strip());
        return toResponse(customer);
    }

    public CustomerResponse update(Long id, CustomerRequest request) {
        validate(request);
        Customer customer = new Customer(id, request.name().strip(), request.email().strip());
        if (!repository.update(customer)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return toResponse(customer);
    }

    public void delete(Long id) {
        if (!repository.delete(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    private void validate(CustomerRequest request) {
        if (request.name() == null || request.name().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name is required");
        }
        if (request.email() == null || !request.email().strip().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter a valid email");
        }
    }

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(customer.id(), customer.name(), customer.email());
    }
}
