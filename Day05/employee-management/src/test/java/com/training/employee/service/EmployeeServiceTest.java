package com.training.employee.service;

import com.training.employee.entity.Employee;
import com.training.employee.exception.EmployeeNotFoundException;
import com.training.employee.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    private EmployeeService employeeService;

    @BeforeEach
    void setUp() {
        employeeService = new EmployeeService(employeeRepository);
    }

    @Test
    void createEmployeeShouldSaveEmployee() {
        Employee employee = new Employee("Harish", "harish@example.com", "IT", 35000);
        when(employeeRepository.save(employee)).thenReturn(employee);

        Employee result = employeeService.createEmployee(employee);

        assertSame(employee, result);
        verify(employeeRepository).save(employee);
    }

    @Test
    void getAllEmployeesShouldReturnEmployees() {
        List<Employee> employees = List.of(
                new Employee("Asha", "asha@example.com", "HR", 30000),
                new Employee("Ravi", "ravi@example.com", "IT", 40000));
        when(employeeRepository.findAll(any(Sort.class))).thenReturn(employees);

        assertEquals(2, employeeService.getAllEmployees().size());
        verify(employeeRepository).findAll(any(Sort.class));
    }

    @Test
    void searchEmployeesShouldPassFilterAndPaginationToRepository() {
        Page<Employee> expected = new PageImpl<>(List.of(
                new Employee("Harish", "harish@example.com", "IT", 35000)));
        when(employeeRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(expected);

        Page<Employee> actual = employeeService.searchEmployees(" harish ", "IT", 1, 5);

        assertSame(expected, actual);
        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(employeeRepository).findAll(any(Specification.class), pageableCaptor.capture());
        assertEquals(1, pageableCaptor.getValue().getPageNumber());
        assertEquals(5, pageableCaptor.getValue().getPageSize());
        assertEquals("id", pageableCaptor.getValue().getSort().getOrderFor("id").getProperty());
    }

    @Test
    void searchEmployeesShouldRejectNegativePage() {
        assertThrows(IllegalArgumentException.class,
                () -> employeeService.searchEmployees("Harish", null, -1, 10));
        verifyNoInteractions(employeeRepository);
    }

    @Test
    void searchEmployeesShouldRejectSizeAboveMaximum() {
        assertThrows(IllegalArgumentException.class,
                () -> employeeService.searchEmployees(null, null, 0, 101));
        verifyNoInteractions(employeeRepository);
    }

    @Test
    void getEmployeeByIdShouldThrowWhenEmployeeDoesNotExist() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class, () -> employeeService.getEmployeeById(99L));
    }

    @Test
    void updateEmployeeShouldSaveUpdatedDetails() {
        Employee existing = new Employee("Old", "old@example.com", "HR", 25000);
        Employee updates = new Employee("New", "new@example.com", "IT", 45000);
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(employeeRepository.save(existing)).thenReturn(existing);

        Employee result = employeeService.updateEmployee(1L, updates);

        assertEquals("New", result.getName());
        assertEquals("new@example.com", result.getEmail());
        assertEquals("IT", result.getDepartment());
        assertEquals(45000, result.getSalary());
        verify(employeeRepository).save(existing);
    }

    @Test
    void deleteEmployeeShouldDeleteExistingEmployee() {
        Employee existing = new Employee("Harish", "harish@example.com", "IT", 35000);
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(existing));

        employeeService.deleteEmployee(1L);

        verify(employeeRepository).delete(existing);
    }
}
