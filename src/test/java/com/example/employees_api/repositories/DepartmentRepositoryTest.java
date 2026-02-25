package com.example.employees_api.repositories;

import com.example.employees_api.dtos.DepartmentDto;
import com.example.employees_api.entities.Department;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class DepartmentRepositoryTest {

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Test
    @DisplayName("Should save and retrieve department")
    void shouldSaveDepartment(){
        Department department = new Department();
        department.setName("IT");

        Department savedDepartment = departmentRepository.save(department);

        assertThat(savedDepartment.getDepartment_id()).isNotNull();

        Department foundDepartment = departmentRepository
                .findById(savedDepartment.getDepartment_id()).orElse(null);

        assertThat(foundDepartment).isNotNull();
        assertThat(foundDepartment.getName()).isEqualTo("IT");
    }

    @Test
    @DisplayName("Should return all departments")
    void shouldFindAllDepartments(){
        // Given
        departmentRepository.save(new Department(new DepartmentDto("Sales")));
        departmentRepository.save(new Department(new DepartmentDto("Finance")));

        // When
        List<Department> departments = departmentRepository.findAll();

        // Then
        assertThat(departments).hasSize(2);

    }
}