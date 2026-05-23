package com.challenge.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.challenge.api.model.CreateEmployeeRequest;
import com.challenge.api.model.Employee;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class EmployeeServiceTest {

    private EmployeeService service;

    @BeforeEach
    void setUp() {
        service = new EmployeeService();
    }

    @Test
    void getAllEmployees_returnsSeededEmployees() {
        List<Employee> employees = service.getAllEmployees();
        assertThat(employees).hasSize(3);
    }

    @Test
    void getEmployeeByUuid_returnsEmployee() {
        Employee first = service.getAllEmployees().get(0);
        Employee found = service.getEmployeeByUuid(first.getUuid());
        assertThat(found.getUuid()).isEqualTo(first.getUuid());
    }

    @Test
    void getEmployeeByUuid_unknownUuid_throws404() {
        assertThatThrownBy(() -> service.getEmployeeByUuid(UUID.randomUUID()))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Employee not found");
    }

    @Test
    void createEmployee_persistsAndReturnsEmployee() {
        CreateEmployeeRequest request = new CreateEmployeeRequest();
        request.setFirstName("Bob");
        request.setLastName("Brown");
        request.setSalary(90000);
        request.setAge(32);
        request.setJobTitle("Developer");
        request.setEmail("bob.brown@company.com");

        Employee created = service.createEmployee(request);

        assertThat(created.getUuid()).isNotNull();
        assertThat(created.getFirstName()).isEqualTo("Bob");
        assertThat(created.getLastName()).isEqualTo("Brown");
        assertThat(created.getFullName()).isEqualTo("Bob Brown");
        assertThat(created.getContractHireDate()).isNotNull();
        assertThat(service.getAllEmployees()).hasSize(4);
    }
}
