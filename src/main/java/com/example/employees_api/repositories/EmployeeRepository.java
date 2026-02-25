package com.example.employees_api.repositories;

import com.example.employees_api.entities.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
     Page<Employee> findByFullName(String name, Pageable pageable);
}
