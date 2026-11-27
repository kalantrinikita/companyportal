package com.learning.companyportal.dto;

import com.learning.companyportal.model.Department;
import com.learning.companyportal.model.Role;

import java.math.BigDecimal;

public record EmployeeUpdateRequest(String name, String email, BigDecimal salary, Department department, Role role) {
}
