package com.learning.companyportal.controller;

import com.learning.companyportal.model.Auditlog;
import com.learning.companyportal.service.AuditService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/audit")
@PreAuthorize("hasRole('HR')")
public class AuditController {

    private final AuditService service;

    public AuditController(AuditService service) {
        this.service = service;
    }

    @GetMapping
    public List<Auditlog> all() {
        return service.findAll();
    }
}