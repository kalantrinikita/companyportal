package com.learning.companyportal.dto;

import com.learning.companyportal.model.SalarySlip;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SalarySlipView(Long id, String employeeName, String salaryMonth, BigDecimal amount, LocalDateTime generatedAt) {

    public static SalarySlipView from (SalarySlip s){
        //System.out.println("Employee class: " + s.getEmployee().getClass());
        return new SalarySlipView(
                s.getId(),
                s.getEmployee().getName(),
                s.getSalaryMonth(),
                s.getAmount(),
                s.getGeneratedAt());
    }
}
