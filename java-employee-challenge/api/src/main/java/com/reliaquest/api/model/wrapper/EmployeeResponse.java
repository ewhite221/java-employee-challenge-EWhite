package com.reliaquest.api.model.wrapper;

import com.reliaquest.api.model.Employee;

public class EmployeeResponse {

    private Employee data;
    private String status;

    public EmployeeResponse() {}

    public EmployeeResponse(Employee data, String status) {
        this.data = data;
        this.status = status;
    }

    public Employee getData() {
        return data;
    }

    public void setData(Employee data) {
        this.data = data;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
