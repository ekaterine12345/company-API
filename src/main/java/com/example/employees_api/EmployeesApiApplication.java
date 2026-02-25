package com.example.employees_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class EmployeesApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmployeesApiApplication.class, args);
    }

}
