package com.learning.companyportal.service;

import com.learning.companyportal.dto.SalarySlipView;
import com.learning.companyportal.model.Employee;
import com.learning.companyportal.model.SalarySlip;
import com.learning.companyportal.repository.EmployeeRepository;
import com.learning.companyportal.repository.SalarySlipRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

@Service
public class SalarySlipService {

    private final SalarySlipRepository repo;
    private final AuditService auditService;
    private final EmployeeRepository employeeRepository;

    public SalarySlipService(SalarySlipRepository repo, AuditService auditService, EmployeeRepository employeeRepository) {
        this.repo = repo;
        this.auditService = auditService;
        this.employeeRepository = employeeRepository;
    }

    @Scheduled(cron = "0 0 1 L * *")
    @Transactional
    public void generateSalarySlips(){
        String month = YearMonth.now().toString();

        for(Employee e : employeeRepository.findAll()){
            if(repo.existsByEmployeeIdAndSalaryMonth(e.getId(), month)){
                continue;
            }
            SalarySlip salarySlip = new SalarySlip();
            salarySlip.setEmployee(e);
            salarySlip.setSalaryMonth(month);
            salarySlip.setGeneratedAt(LocalDateTime.now());
            salarySlip.setAmount(e.getSalary());
            repo.save(salarySlip);
        }
    }

    @Transactional(readOnly = true)
    public List<SalarySlipView> forEmployee(Long employeeId){
        return repo.findByEmployeeId(employeeId).stream()
                .map(SalarySlipView :: from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SalarySlipView> findAllWithEmployee(){
        return repo.findAllWithEmployee().stream()
                .map(SalarySlipView :: from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SalarySlipView> findAll(){
        return repo.findAll().stream()
                .map(SalarySlipView :: from)
                .toList();
    }



}
