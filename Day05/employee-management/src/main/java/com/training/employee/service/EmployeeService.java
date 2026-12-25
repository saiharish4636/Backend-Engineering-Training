package com.training.employee.service;

import com.training.employee.entity.Employee;
import com.training.employee.exception.EmployeeNotFoundException;
import com.training.employee.repository.EmployeeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public Employee createEmployee(Employee employee) { return employeeRepository.save(employee); }

    public List<Employee> getAllEmployees() { return employeeRepository.findAll(Sort.by(Sort.Direction.ASC, "id")); }

    public Page<Employee> searchEmployees(String name, String department, int page, int size) {
        if (page < 0) throw new IllegalArgumentException("Page number must be zero or greater");
        if (size < 1 || size > 100) throw new IllegalArgumentException("Page size must be between 1 and 100");

        Specification<Employee> specification = (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();
        if (name != null && !name.isBlank()) {
            String pattern = "%" + name.trim().toLowerCase() + "%";
            specification = specification.and((root, query, cb) -> cb.like(cb.lower(root.get("name")), pattern));
        }
        if (department != null && !department.isBlank()) {
            String pattern = "%" + department.trim().toLowerCase() + "%";
            specification = specification.and((root, query, cb) -> cb.like(cb.lower(root.get("department")), pattern));
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        return employeeRepository.findAll(specification, pageable);
    }

    public Employee getEmployeeById(Long id) {
        return employeeRepository.findById(id).orElseThrow(() -> new EmployeeNotFoundException(id));
    }

    public Employee updateEmployee(Long id, Employee details) {
        Employee existing = getEmployeeById(id);
        existing.setName(details.getName());
        existing.setEmail(details.getEmail());
        existing.setDepartment(details.getDepartment());
        existing.setSalary(details.getSalary());
        return employeeRepository.save(existing);
    }

    public void deleteEmployee(Long id) { employeeRepository.delete(getEmployeeById(id)); }
}
