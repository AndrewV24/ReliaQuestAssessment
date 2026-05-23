package com.challenge.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.challenge.api.config.SecurityConfig;
import com.challenge.api.model.CreateEmployeeRequest;
import com.challenge.api.model.Employee;
import com.challenge.api.model.EmployeeData;
import com.challenge.api.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EmployeeController.class)
@Import(SecurityConfig.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EmployeeService employeeService;

    @Test
    void getAllEmployees_returns200WithEmployeeList() throws Exception {
        when(employeeService.getAllEmployees()).thenReturn(List.of(mockEmployee()));

        mockMvc.perform(get("/api/v1/employee").with(httpBasic("admin", "secret")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].firstName").value("Jane"))
                .andExpect(jsonPath("$[0].lastName").value("Doe"));
    }

    @Test
    void getAllEmployees_unauthenticated_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/employee")).andExpect(status().isUnauthorized());
    }

    @Test
    void getEmployeeByUuid_returns200() throws Exception {
        Employee employee = mockEmployee();
        when(employeeService.getEmployeeByUuid(employee.getUuid())).thenReturn(employee);

        mockMvc.perform(get("/api/v1/employee/{uuid}", employee.getUuid()).with(httpBasic("admin", "secret")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(employee.getUuid().toString()))
                .andExpect(jsonPath("$.fullName").value("Jane Doe"));
    }

    @Test
    void createEmployee_returns201WithCreatedEmployee() throws Exception {
        CreateEmployeeRequest request = new CreateEmployeeRequest();
        request.setFirstName("Bob");
        request.setLastName("Brown");
        request.setSalary(90000);
        request.setAge(32);
        request.setJobTitle("Developer");
        request.setEmail("bob.brown@company.com");

        when(employeeService.createEmployee(any())).thenReturn(mockEmployee());

        mockMvc.perform(post("/api/v1/employee")
                        .with(httpBasic("admin", "secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    void createEmployee_unauthenticated_returns401() throws Exception {
        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    private Employee mockEmployee() {
        EmployeeData employee = new EmployeeData();
        employee.setUuid(UUID.randomUUID());
        employee.setFirstName("Jane");
        employee.setLastName("Doe");
        employee.setFullName("Jane Doe");
        employee.setSalary(95000);
        employee.setAge(30);
        employee.setJobTitle("Software Engineer");
        employee.setEmail("jane.doe@company.com");
        employee.setContractHireDate(Instant.now());
        return employee;
    }
}
