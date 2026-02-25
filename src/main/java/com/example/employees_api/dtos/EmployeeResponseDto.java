package com.example.employees_api.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
public class EmployeeResponseDto extends EmployeeDto {
    private Long id; // Useful to return the generated ID
    private String fullName;
    private Date joiningDate;

    private String cvFileName;
    private Long department_id;
    private String departmentName;
}