package com.example.employees_api.controllers;

import com.example.employees_api.dtos.ApiResponse;
import com.example.employees_api.dtos.DepartmentDto;
import com.example.employees_api.services.DepartmentService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/department")
public class DepartmentController {
    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping
    public ApiResponse getAllDepartments(){
        return departmentService.getAllDepartments();
    }

    @PostMapping()
    public ApiResponse addDepartment(@RequestBody DepartmentDto departmentDto){
        return departmentService.addDepartment(departmentDto);
    }
}
