package com.example.employees_api.mapper;

import com.example.employees_api.dtos.EmployeeDto;
import com.example.employees_api.dtos.EmployeeResponseDto;
import com.example.employees_api.entities.Employee;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface EmployeeMapper {

    // Map Department ID to Department entity field
    @Mapping(source = "department_id", target = "department.department_id")
    Employee toEntity(EmployeeDto dto);

    // Map Department entity ID back to DTO field
    @Mapping(source = "department.department_id", target = "department_id")
    EmployeeDto toDto(Employee entity);

    @Mapping(source = "department.department_id", target = "department_id")
    @Mapping(source = "department.name", target = "departmentName")
    @Mapping(source = "cv.fileName", target = "cvFileName")
    @Mapping(source = "id", target = "id")
    EmployeeResponseDto toResponseDto(Employee entity);
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEmployeeFromDto(EmployeeDto dto, @MappingTarget Employee entity);
}