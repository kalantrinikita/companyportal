package com.learning.companyportal.service;

import com.learning.companyportal.model.Auditlog;
import com.learning.companyportal.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class AuditService {

    private final AuditLogRepository repo;

    public AuditService(AuditLogRepository repo){
        this.repo = repo;
    }

    public void log(String entity, Long id, String field,
                    Object oldValue, Object newValue, String by){
        Auditlog a = new Auditlog();
        a.setEntityName(entity);
        a.setEntityId(id);
        a.setFieldName(field);
        a.setOldValue(String.valueOf(oldValue));
        a.setNewValue(String.valueOf(newValue));
        a.setChangedBy(by);
        a.setChangedAt(LocalDateTime.now());
        repo.save(a);
    }

    public List<Auditlog> findAll(){
        return repo.findAll();
    }

    public <T> T track(String entity, Long id, String field, T oldValue, T newValue, String by){
        if(newValue == null || sameValue(oldValue, newValue)){
            return oldValue;
        }
        log(entity, id, field, oldValue, newValue, by);
        return newValue;
    }

    private <T> boolean sameValue(T oldValue, T newValue) {
        if(oldValue instanceof BigDecimal x && newValue instanceof BigDecimal y){
            return x.compareTo(y) == 0;
        }
        return Objects.equals(oldValue, newValue);
    }
}
