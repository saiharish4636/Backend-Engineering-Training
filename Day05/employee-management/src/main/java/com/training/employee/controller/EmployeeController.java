package com.training.employee.controller;

import com.training.employee.entity.Employee;
import com.training.employee.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) { this.employeeService = employeeService; }

    @PostMapping
    public Employee createEmployee(@Valid @RequestBody Employee employee) {
        return employeeService.createEmployee(employee);
    }

    // Without query parameters, this keeps the original list endpoint working.
    // Add page/size or filters to receive a paginated result.
    @GetMapping
    public Object getEmployees(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        boolean paginated = page != null || size != null || name != null || department != null;
        if (!paginated) return employeeService.getAllEmployees();
        return employeeService.searchEmployees(name, department,
                page == null ? 0 : page, size == null ? 10 : size);
    }

    @GetMapping("/{id}")
    public Employee getEmployeeById(@PathVariable Long id) { return employeeService.getEmployeeById(id); }

    @PutMapping("/{id}")
    public Employee updateEmployee(@PathVariable Long id, @Valid @RequestBody Employee employee) {
        return employeeService.updateEmployee(id, employee);
    }

    @DeleteMapping("/{id}")
    public String deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return "Employee deleted successfully";
    }
}
