package com.challenge.api.service;

import com.challenge.api.model.CreateEmployeeRequest;
import com.challenge.api.model.Employee;
import com.challenge.api.model.EmployeeData;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EmployeeService {

    private final Map<UUID, Employee> store = new HashMap<>();

    public EmployeeService() {
        addMock("Jane", "Doe", "Software Engineer", 95000, 30, "jane.doe@company.com");
        addMock("John", "Smith", "Product Manager", 110000, 35, "john.smith@company.com");
        addMock("Alice", "Johnson", "QA Engineer", 85000, 28, "alice.johnson@company.com");
    }

    public List<Employee> getAllEmployees() {
        return new ArrayList<>(store.values());
    }

    public Employee getEmployeeByUuid(UUID uuid) {
        Employee employee = store.get(uuid);
        if (employee == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found");
        }
        return employee;
    }

    public Employee createEmployee(CreateEmployeeRequest request) {
        EmployeeData employee = new EmployeeData();
        employee.setUuid(UUID.randomUUID());
        employee.setFirstName(request.getFirstName());
        employee.setLastName(request.getLastName());
        employee.setFullName(request.getFirstName() + " " + request.getLastName());
        employee.setSalary(request.getSalary());
        employee.setAge(request.getAge());
        employee.setJobTitle(request.getJobTitle());
        employee.setEmail(request.getEmail());
        employee.setContractHireDate(Instant.now());
        store.put(employee.getUuid(), employee);
        return employee;
    }

    private void addMock(String first, String last, String title, int salary, int age, String email) {
        EmployeeData employee = new EmployeeData();
        employee.setUuid(UUID.randomUUID());
        employee.setFirstName(first);
        employee.setLastName(last);
        employee.setFullName(first + " " + last);
        employee.setJobTitle(title);
        employee.setSalary(salary);
        employee.setAge(age);
        employee.setEmail(email);
        employee.setContractHireDate(Instant.now());
        store.put(employee.getUuid(), employee);
    }
}
