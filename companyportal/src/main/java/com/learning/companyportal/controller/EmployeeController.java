package com.learning.companyportal.controller;

import com.learning.companyportal.dto.EmployeeSummary;
import com.learning.companyportal.dto.EmployeeUpdateRequest;
import com.learning.companyportal.model.Employee;
import com.learning.companyportal.service.EmployeeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping("/me")
    public ResponseEntity<Employee> me(Authentication auth) {
        Employee e = employeeService.getByEmail(auth.getName());
        return ResponseEntity.ok()
                .eTag(String.valueOf(e.getVersion()))
                .body(e);
    }

    @GetMapping
    public List<?> all(Authentication auth){
        List<Employee> list = employeeService.findAll();
        if(isHr(auth)){
            return list;
        }
        return list.stream().map(EmployeeSummary :: from).toList();
    }

    @PutMapping("/me")
    public ResponseEntity<Employee> updateMe(@RequestBody EmployeeUpdateRequest request,
                                             @RequestHeader(value = "If-Match", required = false) String ifMatch,
                                             Authentication auth) {
        if (ifMatch == null) {
            return ResponseEntity.status(HttpStatus.PRECONDITION_REQUIRED).build();   // 428
        }
        Long expectedVersion = Long.valueOf(ifMatch.replace("\"", ""));

        Employee me = employeeService.getByEmail(auth.getName());
        Employee updated = employeeService.update(me.getId(), request, isHr(auth), auth.getName(), expectedVersion);
        return ResponseEntity.ok()
                .eTag(String.valueOf(updated.getVersion()))
                .body(updated);
    }

    @GetMapping("/{id}")
    public Object one(@PathVariable Long id, Authentication auth){
        Employee e = employeeService.getById(id);
        Object body = isHr(auth)? e : EmployeeSummary.from(e);
        return ResponseEntity.ok()
                .eTag(String.valueOf(e.getVersion()))
                .body(body);
    }

    @PostMapping
    @PreAuthorize("hasRole('HR')")
    public Employee create(@RequestBody Employee e, Authentication auth){
        return employeeService.create(e, auth.getName());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('HR')")
    public ResponseEntity<Employee> update(@PathVariable Long id, @RequestBody EmployeeUpdateRequest request,
                           @RequestHeader(value = "If-Match", required = false) String ifMatch, Authentication auth){
        if(ifMatch == null){
            return ResponseEntity.status(HttpStatus.PRECONDITION_REQUIRED).build();
        }

        Long expectedVersion = Long.valueOf(ifMatch.replace("\"", ""));
        Employee updated = employeeService.update(id, request, true, auth.getName(), expectedVersion);
        return ResponseEntity.ok()
                .eTag(String.valueOf(updated.getVersion()))
                .body(updated);
    }

    private boolean isHr(Authentication auth) {
        return auth.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority()
                        .equals("ROLE_HR"));
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<String> onConflict(){
        return ResponseEntity.status(HttpStatus.PRECONDITION_FAILED)
                .body("Record was changed by someone else. Reload and try again.");
    }
}
