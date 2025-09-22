package com.reliaquest.api.model;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.Range;

public class EmployeeRequest {

    @NotBlank(message = "Name cannot be blank")
    private String name;

    @NotNull(message = "Salary cannot be null") @Min(value = 1, message = "Salary must be greater than zero")
    private Integer salary;

    @NotNull(message = "Age cannot be null") @Range(min = 16, max = 75, message = "Age must be between 16 and 75")
    private Integer age;

    @NotBlank(message = "Title cannot be blank")
    private String title;

    public EmployeeRequest() {}

    public EmployeeRequest(String name, Integer salary, Integer age, String title) {
        this.name = name;
        this.salary = salary;
        this.age = age;
        this.title = title;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getSalary() {
        return salary;
    }

    public void setSalary(Integer salary) {
        this.salary = salary;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}
