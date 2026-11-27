package com.learning.companyportal.repository;

import com.learning.companyportal.model.Auditlog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<Auditlog, Long> {
}
