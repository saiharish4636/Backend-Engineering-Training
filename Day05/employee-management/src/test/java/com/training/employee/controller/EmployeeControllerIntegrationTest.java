package com.training.employee.controller;

import com.training.employee.entity.Employee;
import com.training.employee.exception.EmployeeNotFoundException;
import com.training.employee.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService employeeService;

    @Test
    void getAllEmployeesShouldReturnList() throws Exception {
        when(employeeService.getAllEmployees()).thenReturn(List.of(
                new Employee("Harish", "harish@example.com", "IT", 35000)));

        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Harish"));
    }

    @Test
    void searchAndPaginationShouldReachService() throws Exception {
        Page<Employee> page = new PageImpl<>(
                List.of(new Employee("Harish", "harish@example.com", "IT", 35000)),
                PageRequest.of(0, 5), 1);
        when(employeeService.searchEmployees("Harish", "IT", 0, 5)).thenReturn(page);

        mockMvc.perform(get("/api/employees")
                        .param("name", "Harish")
                        .param("department", "IT")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Harish"))
                .andExpect(jsonPath("$.size").value(5));

        verify(employeeService).searchEmployees("Harish", "IT", 0, 5);
    }

    @Test
    void invalidEmployeeRequestShouldReturnBadRequest() throws Exception {
        String invalidJson = "{\"name\":\"\",\"email\":\"not-an-email\",\"department\":\"\",\"salary\":-1}";

        mockMvc.perform(post("/api/employees")
                        .contentType("application/json")
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Input validation failed"))
                .andExpect(jsonPath("$.validationErrors.name").exists())
                .andExpect(jsonPath("$.validationErrors.email").exists());

        verifyNoInteractions(employeeService);
    }

    @Test
    void missingEmployeeShouldReturnNotFound() throws Exception {
        when(employeeService.getEmployeeById(99L)).thenThrow(new EmployeeNotFoundException(99L));

        mockMvc.perform(get("/api/employees/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void invalidPageSizeShouldReturnBadRequest() throws Exception {
        when(employeeService.searchEmployees(isNull(), isNull(), eq(0), eq(101)))
                .thenThrow(new IllegalArgumentException("Page size must be between 1 and 100"));

        mockMvc.perform(get("/api/employees").param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Page size must be between 1 and 100"));
    }
}
