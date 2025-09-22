package com.reliaquest.api.service;

import com.reliaquest.api.client.EmployeeApiClient;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeRequest;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class EmployeeService {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeService.class);

    private final EmployeeApiClient apiClient;

    public EmployeeService(EmployeeApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public List<Employee> getAllEmployees() {
        logger.info("Starting service - Fetching all employees.");
        return apiClient.fetchAllEmployees();
    }

    public List<Employee> getEmployeesByNameSearch(String name) {
        logger.info("Starting service - Fetching employee by name: {}", name);
        return apiClient.fetchAllEmployees().stream()
                .filter(e -> e.getEmployee_name().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }

    public Employee getEmployeeById(String id) {
        logger.info("Starting service - Fetching employee by id: {}", id);
        return apiClient.fetchEmployeeById(id);
    }

    public Integer getHighestSalaryOfEmployees() {
        logger.info("Starting service - Fetching highest salary of employees.");
        return apiClient.fetchAllEmployees().stream()
                .map(Employee::getEmployee_salary)
                .max(Integer::compareTo)
                .orElse(0);
    }

    public List<String> getTop10HighestEarningEmployeeNames() {
        logger.info("Starting service - Fetching the 10 highest earning employees.");
        return apiClient.fetchAllEmployees().stream()
                .sorted(Comparator.comparing(Employee::getEmployee_salary).reversed())
                .limit(10)
                .map(Employee::getEmployee_name)
                .collect(Collectors.toList());
    }

    public Employee createEmployee(EmployeeRequest request) {
        logger.info("Starting service - Creating Employee request started,");
        return apiClient.createEmployee(request);
    }

    public String deleteEmployeeById(String id) {
        logger.info("Starting service - Delete request started for id: {}", id);

        // get the employee by id
        Employee employeeToDelete = apiClient.fetchEmployeeById(id);
        logger.info("Starting service - Fetching employee for deletion: " + employeeToDelete.getEmployee_name());

        // send the name to the api
        apiClient.deleteEmployee(employeeToDelete.getEmployee_name());

        return employeeToDelete.getEmployee_name();
    }
}
