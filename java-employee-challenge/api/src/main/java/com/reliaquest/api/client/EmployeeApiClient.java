package com.reliaquest.api.client;

import com.reliaquest.api.exceptionHandler.EmployeeNotFoundException;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeRequest;
import com.reliaquest.api.model.wrapper.EmployeeListResponse;
import com.reliaquest.api.model.wrapper.EmployeeResponse;
import java.util.Collections;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Component
public class EmployeeApiClient {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeApiClient.class);

    private final RestTemplate restTemplate;
    private static final String BASE_URL = "http://localhost:8112/api/v1/employee";

    public EmployeeApiClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public List<Employee> fetchAllEmployees() {
        logger.info("Calling fetchAllEmployees API.");
        EmployeeListResponse response = restTemplate.getForObject(BASE_URL, EmployeeListResponse.class);
        logger.info("fetchAllEmployees API call complete. ");
        return (response != null && response.getData() != null) ? response.getData() : Collections.emptyList();
    }

    public Employee fetchEmployeeById(String id) {
        logger.info("Calling fetchEmployeeById API with id: {}", id);
        String url = BASE_URL + "/" + id;
        try {
            EmployeeResponse response = restTemplate.getForObject(url, EmployeeResponse.class);
            logger.info("fetchEmployeeById API call complete.");
            return (response != null) ? response.getData() : null;
        } catch (HttpClientErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                logger.error("Employee not found for id: {}. Exception: {}", id, ex.getMessage());
                throw new EmployeeNotFoundException("Employee with ID " + id + " not found.");
            } else {
                logger.error("HTTP client error while fetching employee by ID {}: {}", id, ex.getMessage(), ex);
                throw ex;
            }
        }
    }

    public Employee createEmployee(EmployeeRequest request) {
        logger.info("Calling createEmployee API for new employee.");
        EmployeeResponse response = restTemplate.postForObject(BASE_URL, request, EmployeeResponse.class);
        logger.info("createEmployee API call complete. ");
        return (response != null) ? response.getData() : null;
    }

    public void deleteEmployee(String employeeName) {
        logger.info("Calling deleteEmployee API with name: {}", employeeName);
        String url = BASE_URL;
        try {
            // Create a JSON object with the employee's name
            String requestBody = "{\"name\": \"" + employeeName + "\"}";

            // Uses RequestEntity.method() to build the request with a DELETE method and a body
            RequestEntity<String> requestEntity = RequestEntity.method(HttpMethod.DELETE, url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody);

            ResponseEntity<Void> response = restTemplate.exchange(requestEntity, Void.class);
            if (response.getStatusCode() == HttpStatus.OK) {
                logger.info("DeleteEmployee API call complete. Employee deleted successfully.");
            }

        } catch (HttpClientErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                logger.error("Employee not found for name: {}", employeeName);
                throw new EmployeeNotFoundException("Employee with name " + employeeName + " not found for deletion.");
            } else {
                logger.error("Exception thrown during delete for name {}: {}", employeeName, ex.getMessage(), ex);
                throw ex;
            }
        }
    }
}
