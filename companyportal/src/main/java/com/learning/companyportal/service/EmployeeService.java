package com.learning.companyportal.service;

import com.learning.companyportal.dto.EmployeeUpdateRequest;
import com.learning.companyportal.model.Employee;
import com.learning.companyportal.repository.EmployeeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepo;
    private final PasswordEncoder encoder;
    private final AuditService auditService;

    public EmployeeService(EmployeeRepository employeeRepo, PasswordEncoder encoder, AuditService auditService) {
        this.employeeRepo = employeeRepo;
        this.encoder = encoder;
        this.auditService = auditService;
    }

    public List<Employee> findAll(){
        return employeeRepo.findAll();
    }

    public Employee getById(Long id){
        return employeeRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found."));
    }

    public Employee getByEmail(String email){
        return employeeRepo.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee with this email not found."));
    }

    @Transactional
    public Employee create(Employee e, String by){
        e.setId(null);
        e.setPassword((encoder.encode(e.getPassword())));
        Employee saved = employeeRepo.save(e);
        auditService.log("EMPLOYEE", saved.getId(), "created", null, saved.getEmail(), by);
        return saved;
    }

    @Transactional
    public Employee update(Long id, EmployeeUpdateRequest updateRequest,
                           boolean byHR, String by, Long expectedVersion){
        Employee existingEmployee = getById(id);

        if(expectedVersion != null && !expectedVersion.equals(existingEmployee.getVersion())){
            throw new ResponseStatusException(HttpStatus.PRECONDITION_FAILED,
                    "Record was changed by someone else. Please reload and try again.");
        }

        existingEmployee.setName(auditService.track("EMPLOYEE", id, "name", existingEmployee.getName(), updateRequest.name(), by));

        if(byHR){
            existingEmployee.setEmail(auditService.track("EMPLOYEE", id, "email", existingEmployee.getEmail(), updateRequest.email(), by));
            existingEmployee.setSalary(auditService.track("EMPLOYEE", id, "salary", existingEmployee.getSalary(), updateRequest.salary(), by));
            existingEmployee.setDepartment(auditService.track("EMPLOYEE", id, "department", existingEmployee.getDepartment(), updateRequest.department(), by));
            existingEmployee.setRole(auditService.track("EMPLOYEE", id, "role", existingEmployee.getRole(), updateRequest.role(), by));
        }
        return employeeRepo.save(existingEmployee);
    }
}
