package com.learning.companyportal.config;

import com.learning.companyportal.model.Company;
import com.learning.companyportal.model.Department;
import com.learning.companyportal.model.Employee;
import com.learning.companyportal.model.Role;
import com.learning.companyportal.repository.CompanyRepository;
import com.learning.companyportal.repository.EmployeeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class DataSeeder implements CommandLineRunner {

    private final EmployeeRepository employees;
    private final CompanyRepository companies;
    private final PasswordEncoder encoder;

    public DataSeeder(EmployeeRepository employees, CompanyRepository companies, PasswordEncoder encoder) {
        this.employees = employees;
        this.companies = companies;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (employees.count() > 0) {
            return;
        }

        Company c = new Company();
        c.setName("Acme Pte Ltd");
        c.setAddress("1 Main Street");
        c.setPhone("61234567");
        companies.save(c);

        add("hr1@acme.com",  "hr123",  "Helen HR",       Department.HR,         Role.HR,       "6000");
        add("emp1@acme.com", "emp123", "John Engineer",  Department.ENGINEER,   Role.EMPLOYEE, "5000");
        add("emp2@acme.com", "emp123", "Amy Accountant", Department.ACCOUNTANT, Role.EMPLOYEE, "4500");
        add("emp3@acme.com", "emp123", "Mike Accountant", Department.ENGINEER, Role.EMPLOYEE, "7500");
        add("emp4@acme.com", "emp123", "Anne Accountant", Department.ACCOUNTANT, Role.EMPLOYEE, "5500");
    }

    private void add(String email, String password, String name, Department d, Role r, String salary) {
        Employee e = new Employee();
        e.setEmail(email);
        e.setPassword(encoder.encode(password));
        e.setName(name);
        e.setDepartment(d);
        e.setRole(r);
        e.setSalary(new BigDecimal(salary));
        employees.save(e);
    }
}