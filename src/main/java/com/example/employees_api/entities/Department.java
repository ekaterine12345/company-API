package com.example.employees_api.entities;

import com.example.employees_api.dtos.DepartmentDto;
import com.fasterxml.jackson.databind.ser.Serializers;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "departments")
public class Department extends BaseEntity<Long> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long department_id;

    private String name;

    @OneToMany(mappedBy = "department")
    private List<Employee> employees;

    public Department(DepartmentDto departmentDto){
        this.name = departmentDto.getName();
    }
}
