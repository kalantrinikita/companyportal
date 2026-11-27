package com.learning.companyportal.service;

import com.learning.companyportal.model.Auditlog;
import com.learning.companyportal.repository.AuditLogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class AuditServiceTest {

    @Mock
    private AuditLogRepository repo;

    @InjectMocks
    private AuditService auditService;

    @Test
    void test_track_returnsNewValueAndWritesAudit_whenValueChanges(){
        String result = auditService.track("EMPLOYEE", 2L, "name", "Evan", "Evan E.", "hr1@acme.com");

        assertThat(result).isEqualTo("Evan E.");

        ArgumentCaptor<Auditlog> captor = ArgumentCaptor.forClass(Auditlog.class);
        verify(repo).save(captor.capture());

        Auditlog saved = captor.getValue();

        assertThat(saved.getChangedBy()).isEqualTo("hr1@acme.com");
        assertThat(saved.getEntityName()).isEqualTo("EMPLOYEE");
        assertThat(saved.getOldValue()).isEqualTo("Evan");
        assertThat(saved.getNewValue()).isEqualTo("Evan E.");
        assertThat(saved.getFieldName()).isEqualTo("name");
    }

    @Test
    void test_track_returnOldValueAndWritesNothing_whenValueIsUnchanged(){
        String result = auditService.track("EMPLOYEE", 2L, "name", "Evan", "Evan", "hr1@acme.com");

        assertThat(result).isEqualTo("Evan");
        verify(repo, never()).save(any());
    }

    @Test
    void test_track_returnsOldValueAndWritesNothing_whenValueIsNull(){
        String result = auditService.track("EMPLOYEE", 2L, "name", "Evan", null, "hr1@acme.com");

        assertThat(result).isEqualTo("Evan");
        verify(repo, never()).save(any());
    }

    @Test
    void test_track_writesNothing_whenSalaryIsSameAmountWithDifferentScale(){
        BigDecimal result = auditService.track("EMPLOYEE", 2L, "salary", new BigDecimal("5000.00"), new BigDecimal("5000"), "hr1@acme.com");
        verify(repo, never()).save(any());
    }

    @Test
    void test_track_writesAudit_whenSalaryActuallyChanges(){
        BigDecimal result = auditService.track("EMPLOYEE", 2L, "salary", new BigDecimal("5000.00"), new BigDecimal("5500"), "hr1@acme.com");
        assertThat(result).isEqualByComparingTo("5500");
        verify(repo).save(any());
    }
}
