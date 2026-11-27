package com.learning.companyportal.dto;

import com.learning.companyportal.model.Department;
import com.learning.companyportal.model.Employee;

public record EmployeeSummary(Long id, String name, Department department, String email) {
    public static EmployeeSummary  from(Employee employee) {
        return new EmployeeSummary(employee.getId(), employee.getName(), employee.getDepartment(), employee.getEmail());
    }
}
