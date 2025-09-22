package com.reliaquest.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import com.reliaquest.api.client.EmployeeApiClient;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeRequest;
import com.reliaquest.api.service.EmployeeService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class EmployeeServiceTest {

    @Mock
    private EmployeeApiClient employeeApiClient;

    @InjectMocks
    private EmployeeService employeeService;

    @Test
    void getAllEmployees_shouldReturnListOfEmployees() {

        Employee employee1 = new Employee("1", "Bill Smith", 60000, 30, "Software Developer", "bsmith@stuff.com");
        when(employeeApiClient.fetchAllEmployees()).thenReturn(List.of(employee1));

        List<Employee> result = employeeService.getAllEmployees();

        // test
        assertEquals(1, result.size());
        assertEquals("Bill Smith", result.get(0).getEmployee_name());
        verify(employeeApiClient, times(1)).fetchAllEmployees();
    }

    @Test
    void getEmployeesByNameSearch_shouldReturnFilteredEmployees() {

        String searchString = "Eric";
        Employee employee1 = new Employee("1", "Eric Brown", 60000, 30, "Software Engineer I", "eborown@company.com");
        Employee employee2 = new Employee("2", "Sandy Smith", 70000, 32, "Project Manager III", "ssmith@internet.com");
        when(employeeApiClient.fetchAllEmployees()).thenReturn(List.of(employee1, employee2));

        List<Employee> result = employeeService.getEmployeesByNameSearch(searchString);

        // test
        assertEquals(1, result.size());
        assertEquals("Eric Brown", result.get(0).getEmployee_name());
    }

    @Test
    void getHighestSalaryOfEmployees_shouldReturnHighestSalary() {

        Employee employee1 = new Employee("1", "John Doe", 60000, 30, "Jr Software Developer", "jdoe@stiff.com");
        Employee employee2 = new Employee("2", "Julie Sanders", 95000, 32, "Project Manager", "jsanders@stuff.com");
        when(employeeApiClient.fetchAllEmployees()).thenReturn(List.of(employee1, employee2));

        int highestSalary = employeeService.getHighestSalaryOfEmployees();

        // test
        assertEquals(95000, highestSalary);
    }

    @Test
    void getTop10HighestEarningEmployeeNames_shouldReturnTopNames() {

        List<Employee> employees = List.of(
                new Employee("1", "Emp1", 100000, 25, "Title1", "email1"),
                new Employee("2", "Emp2", 120000, 30, "Title2", "email2"),
                new Employee("3", "Emp3", 90000, 35, "Title3", "email3"));
        when(employeeApiClient.fetchAllEmployees()).thenReturn(employees);

        List<String> topNames = employeeService.getTop10HighestEarningEmployeeNames();

        // test
        assertEquals(3, topNames.size());
        assertEquals("Emp2", topNames.get(0));
        assertEquals("Emp1", topNames.get(1));
        assertEquals("Emp3", topNames.get(2));
    }

    @Test
    void getEmployeeById_shouldReturnCorrectEmployee() {

        String employeeId = "1";
        Employee expectedEmployee =
                new Employee("1", "Bill Smith", 60000, 30, "Software Engineer", "bsmith@company.com");
        when(employeeApiClient.fetchEmployeeById(employeeId)).thenReturn(expectedEmployee);

        Employee result = employeeService.getEmployeeById(employeeId);

        // test
        assertEquals(expectedEmployee.getEmployee_name(), result.getEmployee_name());
    }

    @Test
    void createEmployee_shouldCallClientAndReturnCreatedEmployee() {

        EmployeeRequest employeeInput = new EmployeeRequest("Jeff Brown", 95000, 28, "Data Analyst");
        Employee createdEmployee = new Employee("2", "Jeff Brown", 95000, 28, "Data Analyst", "jbrown@company.com");
        when(employeeApiClient.createEmployee(any(EmployeeRequest.class))).thenReturn(createdEmployee);

        Employee result = employeeService.createEmployee(employeeInput);

        // test
        assertEquals(createdEmployee, result);
        verify(employeeApiClient, times(1)).createEmployee(employeeInput);
    }

    @Test
    void deleteEmployeeById_shouldCallClientAndReturnMessage() {

        String employeeId = "1";
        String employeeName = "Jeff Brown";
        Employee employeeToDelete =
                new Employee(employeeId, employeeName, 95000, 28, "Data Analyst", "jbrown@company.com");

        // This Mocks the two-step process of fetching by ID, and then deleting by name.
        when(employeeApiClient.fetchEmployeeById(employeeId)).thenReturn(employeeToDelete);
        doNothing().when(employeeApiClient).deleteEmployee(employeeName);

        String result = employeeService.deleteEmployeeById(employeeId);

        // test
        assertEquals(employeeName, result);
        verify(employeeApiClient, times(1)).fetchEmployeeById(employeeId);
        verify(employeeApiClient, times(1)).deleteEmployee(employeeName);
    }
}
