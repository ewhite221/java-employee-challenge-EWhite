package com.reliaquest.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.reliaquest.api.client.EmployeeApiClient;
import com.reliaquest.api.exceptionHandler.EmployeeNotFoundException;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeRequest;
import com.reliaquest.api.model.wrapper.EmployeeListResponse;
import com.reliaquest.api.model.wrapper.EmployeeResponse;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@SpringBootTest
class EmployeeApiClientTest {

    @Autowired
    private EmployeeApiClient employeeApiClient;

    @MockBean
    private RestTemplate restTemplate;

    private static final String BASE_URL = "http://localhost:8112/api/v1/employee";

    @Test
    void fetchAllEmployees_shouldReturnListOfEmployees() {

        Employee employee1 = new Employee("1", "John Doe", 60000, 30, "Software Developer", "jdoe@company.com");
        Employee employee2 = new Employee("2", "Bob Smith", 70000, 28, "Product Manager", "bsmith@stuff.com");
        EmployeeListResponse mockResponse = new EmployeeListResponse();
        mockResponse.setData(List.of(employee1, employee2));

        when(restTemplate.getForObject(eq(BASE_URL), eq(EmployeeListResponse.class)))
                .thenReturn(mockResponse);

        List<Employee> employees = employeeApiClient.fetchAllEmployees();

        // test
        assertNotNull(employees);
        assertEquals(2, employees.size());
        assertEquals("John Doe", employees.get(0).getEmployee_name());
    }

    @Test
    void fetchEmployeeById_shouldReturnEmployee_whenFound() {

        String employeeId = "1";
        Employee employee =
                new Employee(employeeId, "Tom Brown", 60000, 30, "Software Engineer", "tborown@website.com");
        EmployeeResponse mockResponse = new EmployeeResponse();
        mockResponse.setData(employee);

        when(restTemplate.getForObject(eq(BASE_URL + "/" + employeeId), eq(EmployeeResponse.class)))
                .thenReturn(mockResponse);

        Employee fetchedEmployee = employeeApiClient.fetchEmployeeById(employeeId);

        // test
        assertNotNull(fetchedEmployee);
        assertEquals(employeeId, fetchedEmployee.getId());
    }

    @Test
    void fetchEmployeeById_shouldThrowNotFoundException_whenEmployeeIsNotFound() {

        String employeeId = "999";
        when(restTemplate.getForObject(eq(BASE_URL + "/" + employeeId), eq(EmployeeResponse.class)))
                .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));

        // test
        assertThrows(EmployeeNotFoundException.class, () -> employeeApiClient.fetchEmployeeById(employeeId));
    }

    @Test
    void createEmployee_shouldReturnCreatedEmployee() {

        EmployeeRequest request = new EmployeeRequest("Jane Doe", 95000, 28, "Data Analyst");
        Employee createdEmployee = new Employee("3", "Jane Doe", 95000, 28, "Data Analyst", "ssmithers@company.com");
        EmployeeResponse mockResponse = new EmployeeResponse();
        mockResponse.setData(createdEmployee);

        when(restTemplate.postForObject(eq(BASE_URL), any(EmployeeRequest.class), eq(EmployeeResponse.class)))
                .thenReturn(mockResponse);

        Employee result = employeeApiClient.createEmployee(request);

        // test
        assertNotNull(result);
        assertEquals("Jane Doe", result.getEmployee_name());
    }

    @Test
    void deleteEmployee_shouldReturn200_whenSuccessful() {

        String employeeName = "Bob Smith";
        ResponseEntity<Void> successResponse =
                ResponseEntity.status(HttpStatus.OK).build();

        when(restTemplate.exchange(any(RequestEntity.class), eq(Void.class))).thenReturn(successResponse);

        // test - assert that no exception is thrown, which is a success.
        employeeApiClient.deleteEmployee(employeeName);
    }

    @Test
    void deleteEmployee_shouldThrowNotFoundException_whenEmployeeIsNotFound() {

        String employeeName = "NonExistentEmployee";

        when(restTemplate.exchange(any(RequestEntity.class), eq(Void.class)))
                .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));

        // test
        assertThrows(EmployeeNotFoundException.class, () -> employeeApiClient.deleteEmployee(employeeName));
    }

    @Test
    void fetchAllEmployees_shouldReturnEmptyList_whenDataIsNull() {

        EmployeeListResponse mockResponse = new EmployeeListResponse();
        mockResponse.setData(null);
        when(restTemplate.getForObject(eq(BASE_URL), eq(EmployeeListResponse.class)))
                .thenReturn(mockResponse);

        List<Employee> employees = employeeApiClient.fetchAllEmployees();

        // test
        assertNotNull(employees);
        assertEquals(0, employees.size());
    }

    @Test
    void fetchAllEmployees_shouldReturnEmptyList_whenResponseIsNull() {

        when(restTemplate.getForObject(eq(BASE_URL), eq(EmployeeListResponse.class)))
                .thenReturn(null);

        List<Employee> employees = employeeApiClient.fetchAllEmployees();

        // test
        assertNotNull(employees);
        assertEquals(0, employees.size());
    }
}
