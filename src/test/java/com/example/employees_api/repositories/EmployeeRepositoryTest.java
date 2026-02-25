package com.example.employees_api.repositories;

import static org.junit.jupiter.api.Assertions.*;

import com.example.employees_api.entities.Department;
import com.example.employees_api.entities.Employee;
import com.example.employees_api.entities.EmployeeCV;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class EmployeeRepositoryTest {
    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Test
    @DisplayName("Should save employee with department")
    void shouldSaveEmployeeWithDepartment() {
        // Given
        Department department = new Department();
        department.setName("IT");
        department = departmentRepository.save(department);

        Employee employee = new Employee();
        employee.setFullName("John Doe");
        employee.setJoiningDate(new Date());
        employee.setDepartment(department);

        // When
        Employee savedEmployee = employeeRepository.save(employee);

        // Then
        assertThat(savedEmployee.getId()).isNotNull();
        assertThat(savedEmployee.getDepartment().getName()).isEqualTo("IT");
    }

    @Test
    @DisplayName("Should find employee by full name with pagination")
    void shouldFindByFullName() {
        // Given
        Department department = new Department();
        department.setName("IT");
        department = departmentRepository.save(department);


        Employee employee = new Employee();
        employee.setFullName("John Doe");
        employee.setJoiningDate(new Date());
        employee.setDepartment(department);
        employeeRepository.save(employee);

        // When
        Page<Employee> page = employeeRepository
                .findByFullName("John Doe", PageRequest.of(0, 5) );

        // Then
        assertThat(page.getContent()).hasSize(1);
        assertThat(page.getContent().get(0).getFullName()).isEqualTo("John Doe");
    }


    @Test
    @DisplayName("Should cascade save EmployeeCV")
    void shouldCascadeSaveEmployeeCV(){
        // Given
        Department department = new Department();
        department.setName("IT");
        department = departmentRepository.save(department);

        Employee employee = new Employee();
        employee.setFullName("Jane Doe");
        employee.setJoiningDate(new Date());
        employee.setDepartment(department);

        EmployeeCV cv = new EmployeeCV();
        cv.setFileName("cv.pdf");
        cv.setContentType("application/pdf");
        cv.setFilePath("path");

        // When
        employee.setCv(cv);

        Employee savedEmployee = employeeRepository.save(employee);

        // Then
        assertThat(savedEmployee.getCv()).isNotNull();
        assertThat(savedEmployee.getCv().getFileName()).isEqualTo("cv.pdf");
    }

    @Test
    @DisplayName("Should remove CV due to orphanRemoval")
    void shouldRemoveOrphanCV(){
        // Given
        Department department = new Department();
        department.setName("IT");
        department = departmentRepository.save(department);


        Employee employee = new Employee();
        employee.setFullName("Jane Doe");
        employee.setJoiningDate(new Date());
        employee.setDepartment(department);

        EmployeeCV cv = new EmployeeCV();
        cv.setFileName("cv.pdf");

        employee.setCv(cv);
        Employee savedEmployee =  employeeRepository.save(employee);

        // When
        // Remove relation
        savedEmployee.setCv(null);
        savedEmployee =  employeeRepository.save(savedEmployee);

        // Then
        assertThat(savedEmployee.getCv()).isNull();


    }
}