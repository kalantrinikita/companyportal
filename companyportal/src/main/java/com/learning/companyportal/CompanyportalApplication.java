package com.learning.companyportal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CompanyportalApplication {

	public static void main(String[] args) {
		SpringApplication.run(CompanyportalApplication.class, args);
	}

}
