package com.learning.companyportal.repository;

import com.learning.companyportal.model.Department;
import com.learning.companyportal.model.Employee;
import com.learning.companyportal.model.Role;
import com.learning.companyportal.model.SalarySlip;
import jakarta.persistence.EntityManager;
import org.hibernate.Hibernate;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

@DataJpaTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
public class SalarySlipRepositoryTest {

    @Autowired
    private SalarySlipRepository slipRepo;

    @Autowired
    private EntityManager em;
    
    private Statistics stats;
    private Employee evan;
    private Employee amy;
    private Employee helen;

    @BeforeEach
    void setUp(){
        stats = em.getEntityManagerFactory().unwrap(SessionFactory.class).getStatistics();
        evan = persistEmployee("Evan Engineer", "emp1@acme.com");
        amy = persistEmployee("Amy Accountant", "emp2@acme.com");
        helen = persistEmployee("Helen HR", "hr1@acme.com");

        persistSlip(evan, "2026-10");
        persistSlip(amy, "2026-10");
        persistSlip(helen, "2026-10");
        persistSlip(evan,  "2026-09");

        em.flush();
        em.clear();
        stats.clear();

    }

    @Test
    void findAllWithEmployee_loadsSlipsAndEmployees_inOneQuery() {
        List<SalarySlip> slips = slipRepo.findAllWithEmployee();

        // checks the real data, and reading the names also touches every employee
        assertThat(slips)
                .extracting(s -> s.getEmployee().getName(), SalarySlip::getSalaryMonth)
                .containsExactlyInAnyOrder(
                        tuple("Evan Engineer",  "2026-10"),
                        tuple("Amy Accountant", "2026-10"),
                        tuple("Helen HR",       "2026-10"),
                        tuple("Evan Engineer",  "2026-09"));

        assertThat(slips).allMatch(s -> Hibernate.isInitialized(s.getEmployee()));
        assertThat(stats.getPrepareStatementCount()).isEqualTo(1);
    }

    private void persistSlip(Employee employee, String month) {
        SalarySlip s = new SalarySlip();
        s.setEmployee(employee);
        s.setSalaryMonth(month);
        s.setAmount(employee.getSalary());
        s.setGeneratedAt(LocalDateTime.now());
        em.persist(s);
    }

    @Test
    void findAll_causesNPlusOne_oneExtraQueryPerEmployee(){
        List<SalarySlip> slips = slipRepo.findAll();
        slips.forEach(s -> s.getEmployee().getName());

        assertThat(stats.getPrepareStatementCount()).equals(4);
    }

    @Test
    void findByEmployeeId_returnsOnlyThatEmployeesSlips() {
        List<SalarySlip> slips = slipRepo.findByEmployeeId(evan.getId());

        assertThat(slips)
                .extracting(SalarySlip::getSalaryMonth)
                .containsExactlyInAnyOrder("2026-10", "2026-09");
    }

    @Test
    void existsByEmployeeIdAndSalaryMonth_detectsExistingSlip() {
        assertThat(slipRepo.existsByEmployeeIdAndSalaryMonth(amy.getId(), "2026-10")).isTrue();
        assertThat(slipRepo.existsByEmployeeIdAndSalaryMonth(amy.getId(), "2026-09")).isFalse();
    }


    private Employee persistEmployee(String name, String email) {
        Employee e = new Employee();
        e.setName(name);
        e.setEmail(email);
        e.setPassword("x");
        e.setSalary(new BigDecimal("5000"));
        e.setDepartment(Department.ENGINEER);
        e.setRole(Role.EMPLOYEE);
        em.persist(e);
        return e;
    }

}
