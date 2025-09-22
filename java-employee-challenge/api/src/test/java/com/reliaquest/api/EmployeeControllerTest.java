package com.reliaquest.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reliaquest.api.controller.EmployeeController;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeRequest;
import com.reliaquest.api.service.EmployeeService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EmployeeController.class)
public class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllEmployees_shouldReturnOkAndListOfEmployees() throws Exception {

        Employee employee1 =
                new Employee("1", "William Franklin", 60000, 30, "Software Engineer", "wfrranklin@company.com");
        when(employeeService.getAllEmployees()).thenReturn(List.of(employee1));

        // test
        mockMvc.perform(get("/employee"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].employee_name").value("William Franklin"));
    }

    @Test
    void createEmployee_shouldReturnCreatedAndNewEmployee() throws Exception {

        EmployeeRequest employeeInput = new EmployeeRequest("Jeff Brown", 95000, 28, "Data Analyst");
        Employee createdEmployee = new Employee("2", "Jeff Brown", 95000, 28, "Data Analyst", "jbrown@company.com");
        when(employeeService.createEmployee(any(EmployeeRequest.class))).thenReturn(createdEmployee);

        /// test
        mockMvc.perform(post("/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employeeInput)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.employee_name").value("Jeff Brown"));
    }

    @Test
    void getEmployeeById_shouldReturnOkAndEmployee() throws Exception {

        String employeeId = "1";
        Employee employee =
                new Employee(employeeId, "Bill Williams", 60000, 30, "Software Engineer II", "bwilliams@thenet.com");
        when(employeeService.getEmployeeById(employeeId)).thenReturn(employee);

        // test
        mockMvc.perform(get("/employee/{id}", employeeId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(employeeId));
    }

    @Test
    void deleteEmployeeById_shouldReturnOkAndMessage() throws Exception {

        String employeeId = "1";
        String deletionMessage = "Employee with ID 1 deleted.";
        when(employeeService.deleteEmployeeById(employeeId)).thenReturn(deletionMessage);

        // test
        mockMvc.perform(delete("/employee/{id}", employeeId))
                .andExpect(status().isOk())
                .andExpect(content().string(deletionMessage));
    }

    @Test
    void getHighestSalaryOfEmployees_shouldReturnOkAndSalary() throws Exception {

        int highestSalary = 120000;
        when(employeeService.getHighestSalaryOfEmployees()).thenReturn(highestSalary);

        // test
        mockMvc.perform(get("/employee/highestSalary"))
                .andExpect(status().isOk())
                .andExpect(content().string(String.valueOf(highestSalary)));
    }

    @Test
    void getTopTenHighestEarningEmployeeNames_shouldReturnOkAndList() throws Exception {

        List<String> topTenNames = List.of("John Smith", "Jane Wilson");
        when(employeeService.getTop10HighestEarningEmployeeNames()).thenReturn(topTenNames);

        // test
        mockMvc.perform(get("/employee/topTenHighestEarningEmployeeNames"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("John Smith"))
                .andExpect(jsonPath("$[1]").value("Jane Wilson"));
    }
}
