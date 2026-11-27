package com.learning.companyportal.service;

import com.learning.companyportal.dto.CompanyUpdateRequest;
import com.learning.companyportal.model.Company;
import com.learning.companyportal.repository.CompanyRepository;
import org.springframework.stereotype.Service;

@Service
public class CompanyService {

    private final CompanyRepository companyRepo;
    private final AuditService auditService;

    public CompanyService(CompanyRepository companyRepo, AuditService auditService) {
        this.companyRepo = companyRepo;
        this.auditService = auditService;
    }

    public Company get(){
        return companyRepo.findAll().get(0);
    }

    public Company update(CompanyUpdateRequest request, String by){
        Company c = get();
        Long id = c.getId();

        c.setName(auditService.track("COMPANY", id, "name", c.getName(), request.name(), by));
        c.setAddress(auditService.track("COMPANY", id, "address", c.getAddress(), request.address(), by));
        c.setPhone(auditService.track("COMPANY", id, "phone", c.getPhone(), request.phone(), by));

        return companyRepo.save(c);
    }

}
