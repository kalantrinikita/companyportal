package com.learning.companyportal.controller;

import com.learning.companyportal.dto.CompanyUpdateRequest;
import com.learning.companyportal.model.Company;
import com.learning.companyportal.service.CompanyService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/company")
public class CompanyController {

    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @GetMapping
    public Company get(){
        return companyService.get();
    }

    @PutMapping
    @PreAuthorize("hasRole('HR')")
    public Company update(@RequestBody CompanyUpdateRequest c, Authentication auth){
        return companyService.update(c, auth.getName());
    }
}
