package com.example.employees_api.mapper;

import com.example.employees_api.dtos.DepartmentDto;
import com.example.employees_api.dtos.EmployeeDto;
import com.example.employees_api.entities.Department;
import com.example.employees_api.entities.Employee;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DepartmentMapper {

//    @Mapping(source = "department.department_id", target = "department_id")
    DepartmentDto toDto(Department entity);
}
