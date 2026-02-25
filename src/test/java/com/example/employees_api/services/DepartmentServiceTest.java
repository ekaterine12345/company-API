package com.example.employees_api.services;

import com.example.employees_api.dtos.ApiResponse;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import com.example.employees_api.dtos.DepartmentDto;
import com.example.employees_api.entities.Department;
import com.example.employees_api.mapper.DepartmentMapper;
import com.example.employees_api.repositories.DepartmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DepartmentServiceTest {

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private DepartmentMapper departmentMapper;

    @InjectMocks
    private DepartmentService departmentService;

    @Test
    void shouldReturnAllDepartments(){
        // Given
        String departmentName = "IT";

        Department department = new Department();
        department.setName(departmentName);

        DepartmentDto departmentDto = new DepartmentDto(departmentName);

        // When
        when(departmentRepository.findAll()).thenReturn(List.of(department));
        when(departmentMapper.toDto(department)).thenReturn(departmentDto);

        ApiResponse response = departmentService.getAllDepartments();

        // Then
        assertThat(response.getData()).isNotEmpty();
        assertTrue(response.getErrors().isEmpty());
        assertTrue(response.getData().containsKey("departments"));

        verify(departmentRepository).findAll();

    }

    @Test
    void shouldAddDepartment() {
        // Given
        DepartmentDto dto = new DepartmentDto("Finance");
        Department department = new Department(dto);

        // When
        when(departmentRepository.save(any())).thenReturn(department);
        when(departmentMapper.toDto(any())).thenReturn(dto);

        ApiResponse response = departmentService.addDepartment(dto);

        // Then
        assertThat(response.getData()).isNotEmpty();
        assertTrue(response.getErrors().isEmpty());
        assertTrue(response.getData().containsKey("department"));

        verify(departmentRepository, times(1)).save(any(Department.class));

    }

    @Test
    void shouldThrowIfDepartmentIsNull() {
        assertThatThrownBy(() -> departmentService.addDepartment(null))
                .isInstanceOf(NullPointerException.class);
    }
    }