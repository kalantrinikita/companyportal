package com.learning.companyportal.repository;

import com.learning.companyportal.model.SalarySlip;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface SalarySlipRepository extends JpaRepository<SalarySlip, Long> {
    List<SalarySlip> findByEmployeeId(Long employeeId);
    boolean existsByEmployeeIdAndSalaryMonth(Long employeeId, String salaryMonth);

    @Query("select s from SalarySlip  s join fetch s.employee")
    List<SalarySlip> findAllWithEmployee();

    //@EntityGraph(attributePaths = "employee")
    List<SalarySlip> findAll();
}
