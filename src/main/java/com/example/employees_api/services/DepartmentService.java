package com.example.employees_api.services;


import com.example.employees_api.dtos.ApiResponse;
import com.example.employees_api.dtos.DepartmentDto;
import com.example.employees_api.entities.Department;
import com.example.employees_api.entities.Employee;
import com.example.employees_api.mapper.DepartmentMapper;
import com.example.employees_api.repositories.DepartmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DepartmentService {
    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;

    public DepartmentService(DepartmentRepository departmentRepository, DepartmentMapper departmentMapper) {
        this.departmentRepository = departmentRepository;
        this.departmentMapper = departmentMapper;
    }


    public ApiResponse getAllDepartments() {
        List<DepartmentDto> departments = departmentRepository.findAll()
                .stream().map(departmentMapper :: toDto).collect(Collectors.toList());
        return new ApiResponse("departments", departments);
    }

    public ApiResponse addDepartment(DepartmentDto departmentDto){
        if (departmentDto == null) {
            throw new NullPointerException("Department should not be empty!");
        }
        Department department = new Department(departmentDto);

        return new ApiResponse("department", departmentMapper.toDto(departmentRepository.save(department)) );
    }
}
