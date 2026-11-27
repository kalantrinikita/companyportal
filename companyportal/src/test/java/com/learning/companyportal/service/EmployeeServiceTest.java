package com.learning.companyportal.service;

import com.learning.companyportal.dto.EmployeeUpdateRequest;
import com.learning.companyportal.model.Department;
import com.learning.companyportal.model.Employee;
import com.learning.companyportal.model.Role;
import com.learning.companyportal.repository.AuditLogRepository;
import com.learning.companyportal.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock private EmployeeRepository repo;
    @Mock private AuditLogRepository auditRepo;
    @Mock private PasswordEncoder encoder;

    private EmployeeService service;

    @BeforeEach
    void setUp() {
        // real AuditService on top of a mocked repository (see note below)
        service = new EmployeeService(repo, encoder, new AuditService(auditRepo));
    }

    // a fresh employee as it would come from the database
    private Employee existingEmployee() {
        Employee e = new Employee();
        e.setId(2L);
        e.setEmail("emp1@acme.com");
        e.setName("Evan");
        e.setSalary(new BigDecimal("5000.00"));
        e.setDepartment(Department.ENGINEER);
        e.setRole(Role.EMPLOYEE);
        e.setVersion(0L);
        return e;
    }

    // make repo.save(...) return whatever it was given
    private void saveReturnsArgument() {
        when(repo.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void update_byEmployee_changesNameOnly() {
        when(repo.findById(2L)).thenReturn(Optional.of(existingEmployee()));
        saveReturnsArgument();

        EmployeeUpdateRequest req = new EmployeeUpdateRequest(
                "Evan E.", "hacker@acme.com", new BigDecimal("99999"), Department.HR, Role.HR);

        Employee result = service.update(2L, req, false, "emp1@acme.com", null);

        assertThat(result.getName()).isEqualTo("Evan E.");
        assertThat(result.getEmail()).isEqualTo("emp1@acme.com");          // unchanged
        assertThat(result.getSalary()).isEqualByComparingTo("5000");       // unchanged
        assertThat(result.getDepartment()).isEqualTo(Department.ENGINEER); // unchanged
        assertThat(result.getRole()).isEqualTo(Role.EMPLOYEE);             // unchanged

        verify(auditRepo, times(1)).save(any());   // only the name change is audited
    }

    @Test
    void update_byHr_changesRestrictedFields_andAuditsEachChange() {
        when(repo.findById(2L)).thenReturn(Optional.of(existingEmployee()));
        saveReturnsArgument();

        EmployeeUpdateRequest req = new EmployeeUpdateRequest(
                null, null, new BigDecimal("5500"), Department.ACCOUNTANT, null);

        Employee result = service.update(2L, req, true, "hr1@acme.com", 0L);

        assertThat(result.getSalary()).isEqualByComparingTo("5500");
        assertThat(result.getDepartment()).isEqualTo(Department.ACCOUNTANT);
        assertThat(result.getName()).isEqualTo("Evan");                    // not sent, unchanged

        verify(auditRepo, times(2)).save(any());   // salary + department
    }

    @Test
    void update_throws412_andSavesNothing_whenVersionIsStale() {
        when(repo.findById(2L)).thenReturn(Optional.of(existingEmployee()));   // current version 0

        EmployeeUpdateRequest req = new EmployeeUpdateRequest(
                null, null, new BigDecimal("5500"), null, null);

        assertThatThrownBy(() -> service.update(2L, req, true, "hr1@acme.com", 5L))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        ex -> assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.PRECONDITION_FAILED));

        verify(repo, never()).save(any());
        verify(auditRepo, never()).save(any());
    }

    @Test
    void update_skipsVersionCheck_whenExpectedVersionIsNull() {
        when(repo.findById(2L)).thenReturn(Optional.of(existingEmployee()));
        saveReturnsArgument();

        EmployeeUpdateRequest req = new EmployeeUpdateRequest("Evan E.", null, null, null, null);

        Employee result = service.update(2L, req, false, "emp1@acme.com", null);

        assertThat(result.getName()).isEqualTo("Evan E.");
    }

    @Test
    void getById_throws404_whenEmployeeDoesNotExist() {
        when(repo.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(99L))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        ex -> assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    void create_encodesPassword_resetsId_andWritesAudit() {
        Employee incoming = new Employee();
        incoming.setId(99L);                       // client tried to choose an id
        incoming.setEmail("emp3@acme.com");
        incoming.setPassword("emp123");

        when(encoder.encode("emp123")).thenReturn("hashed-password");
        when(repo.save(any(Employee.class))).thenAnswer(inv -> {
            Employee arg = inv.getArgument(0);
            assertThat(arg.getId()).isNull();      // id was cleared before saving
            arg.setId(10L);                        // pretend the database generated it
            return arg;
        });

        Employee saved = service.create(incoming, "hr1@acme.com");

        ArgumentCaptor<Employee> captor = ArgumentCaptor.forClass(Employee.class);
        verify(repo).save(captor.capture());
        assertThat(captor.getValue().getPassword()).isEqualTo("hashed-password");
        assertThat(saved.getId()).isEqualTo(10L);

        verify(auditRepo).save(any());             // "created" audit row
    }
}