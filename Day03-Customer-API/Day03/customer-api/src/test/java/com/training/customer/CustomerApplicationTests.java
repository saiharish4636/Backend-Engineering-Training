package com.training.customer;

import com.training.customer.dto.CustomerResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CustomerApplicationTests {
    private static final String URL = "/api/customers";
    private static final String CUSTOMER = """
            {"name":"Anita","email":"anita@example.com"}
            """;

    private final MockMvc mvc;
    private final ObjectMapper mapper;

    @Autowired
    CustomerApplicationTests(MockMvc mvc, ObjectMapper mapper) {
        this.mvc = mvc;
        this.mapper = mapper;
    }

    @Test
    void applicationStartsAndListsCustomers() throws Exception {
        mvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void createAndRetrieveCustomer() throws Exception {
        Long id = createCustomer();
        mvc.perform(get(URL + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Anita"))
                .andExpect(jsonPath("$.email").value("anita@example.com"));
    }

    @Test
    void updateCustomer() throws Exception {
        Long id = createCustomer();
        String updated = """
                {"name":"Ravi","email":"ravi@example.com"}
                """;
        mvc.perform(put(URL + "/{id}", id).contentType(APPLICATION_JSON).content(updated))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));
        mvc.perform(get(URL + "/{id}", id))
                .andExpect(jsonPath("$.name").value("Ravi"))
                .andExpect(jsonPath("$.email").value("ravi@example.com"));
    }

    @Test
    void deleteCustomer() throws Exception {
        Long id = createCustomer();
        mvc.perform(delete(URL + "/{id}", id))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
        mvc.perform(get(URL + "/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void missingCustomerReturns404() throws Exception {
        String missing = URL + "/99999";
        mvc.perform(get(missing)).andExpect(status().isNotFound());
        mvc.perform(put(missing).contentType(APPLICATION_JSON).content(CUSTOMER))
                .andExpect(status().isNotFound());
        mvc.perform(delete(missing)).andExpect(status().isNotFound());
    }

    @Test
    void invalidRequestsReturn400() throws Exception {
        mvc.perform(post(URL).contentType(APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest());
        mvc.perform(post(URL).contentType(APPLICATION_JSON).content("""
                {"name":" ","email":"anita@example.com"}
                """)).andExpect(status().isBadRequest());
        mvc.perform(post(URL).contentType(APPLICATION_JSON).content("""
                {"name":"Anita","email":"invalid"}
                """)).andExpect(status().isBadRequest());
    }

    private Long createCustomer() throws Exception {
        String body = mvc.perform(post(URL).contentType(APPLICATION_JSON).content(CUSTOMER))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn().getResponse().getContentAsString();
        return mapper.readValue(body, CustomerResponse.class).id();
    }
}
