package com.learning.companyportal.controller;

import com.learning.companyportal.dto.SalarySlipView;
import com.learning.companyportal.service.EmployeeService;
import com.learning.companyportal.service.SalarySlipService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/salary-slips")
public class SalarySlipController {

    private final SalarySlipService slips;
    private final EmployeeService employees;

    public SalarySlipController(SalarySlipService slips, EmployeeService employees) {
        this.slips = slips;
        this.employees = employees;
    }

    @GetMapping("/me")
    public List<SalarySlipView> mine(Authentication auth){
        Long myId = employees.getByEmail(auth.getName()).getId();
        return slips.forEmployee(myId);
    }

    @GetMapping("/employee/{id}")
    @PreAuthorize("hasRole('HR')")
    public List<SalarySlipView> forEmployee(@PathVariable Long id){
        return slips.forEmployee(id);
    }

    @GetMapping
    @PreAuthorize("hasRole('HR')")
    public List<SalarySlipView> all(){
        return slips.findAllWithEmployee();
        //return slips.findAll();
    }

    @PostMapping("/generate")
    @PreAuthorize("hasRole('HR')")
    public String generate() {
        slips.generateSalarySlips();
        return "Salary slips generated";
    }

}
