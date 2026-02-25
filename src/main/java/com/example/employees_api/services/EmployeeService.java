package com.example.employees_api.services;

import com.example.employees_api.dtos.ApiResponse;
import com.example.employees_api.dtos.EmployeeDto;
import com.example.employees_api.dtos.EmployeeResponseDto;
import com.example.employees_api.dtos.FileDownloadDto;
import com.example.employees_api.entities.Department;
import com.example.employees_api.entities.Employee;
import com.example.employees_api.entities.EmployeeCV;
import com.example.employees_api.exceptions.FileNotFoundException;
import com.example.employees_api.mapper.EmployeeMapper;
import com.example.employees_api.repositories.DepartmentRepository;
import com.example.employees_api.repositories.EmployeeRepository;
import jakarta.persistence.EntityNotFoundException;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class EmployeeService {
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeMapper employeeMapper;

    private final FileStorageService fileStorageService;

    @Autowired
    public EmployeeService(EmployeeRepository employeeRepository,
                           DepartmentRepository departmentRepository,
                           EmployeeMapper employeeMapper,
                           FileStorageService fileStorageService) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.employeeMapper = employeeMapper;
        this.fileStorageService = fileStorageService;
    }

    public List<EmployeeResponseDto> getAllEmployees(Pageable pageable, String search) {
        Page<Employee> employees = (search == null)
                ? employeeRepository.findAll(pageable)
                : employeeRepository.findByFullName(search, pageable);

        return employees.stream()
                .map(employeeMapper::toResponseDto).
                collect(Collectors.toList());
    }

    public ApiResponse getById(Long id){
        return new ApiResponse("employee", employeeMapper.toResponseDto(getEmployeeById(id))) ;  // for controller
    }

    private Employee getEmployeeById(Long id){   // helper method
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found"));
        return employee;  // for getting employee object by ID
    }

    @Transactional
    public EmployeeResponseDto addEmployee(@Valid EmployeeDto employeeDto, MultipartFile cvFile) throws IOException {
        Employee employee = employeeMapper.toEntity(employeeDto);

        Department department = departmentRepository.findById(employeeDto.getDepartment_id())
                    .orElseThrow(() -> new EntityNotFoundException("Department not found"));
        employee.setDepartment(department);

        employee =  employeeRepository.save(employee);  // Save initially to get the ID

        if (cvFile != null && !cvFile.isEmpty()) {
             return updateCv(employee.getId(), cvFile) ;  // employeeRepository.save(employee);
        }

      return employeeMapper.toResponseDto(employee); // employeeMapper.toDto(employee);
    }


    @Transactional
    public EmployeeResponseDto updateCv(Long id, MultipartFile cvFile) throws IOException {

        Employee employee = getEmployeeById(id);

        if (cvFile == null || cvFile.isEmpty()) {
            throw new IllegalArgumentException("CV file is required");
        }

        // Update CV Entity fields
        EmployeeCV cv = employee.getCv();

        // deleting Physical CV file  if exists
        if (cv == null) {
            cv = new EmployeeCV();
            cv.setEmployee(employee);

        } else{
            fileStorageService.deleteFile(cv.getFilePath());
        }

        // Creating Directory and uploading file
        String filePath = fileStorageService.saveCvFile(employee.getId(), cvFile);


        cv.setFileName(cvFile.getOriginalFilename());
        cv.setFilePath(filePath);
        cv.setContentType(cvFile.getContentType());
        employee.setCv(cv);

        System.out.println("Employee CV " + employee.getCv().getFileName());

        return employeeMapper.toResponseDto(employeeRepository.save(employee));
    }


    public FileDownloadDto getCvResource(Long id) throws MalformedURLException {
        Employee employee = getEmployeeById(id);
        EmployeeCV cv = employee.getCv();

        if (cv == null || cv.getFilePath() == null) {
            throw new EntityNotFoundException("CV not found for employee id: " + id);
        }

        Resource resource = fileStorageService.loadFileAsResource(cv.getFilePath());

        return new FileDownloadDto(resource, cv.getFileName(), cv.getContentType());
    }

    public EmployeeResponseDto updateEmployee(Long id, EmployeeDto employeeDto) {
        Employee employee = getEmployeeById(id);
        employeeMapper.updateEmployeeFromDto(employeeDto, employee);
        return  employeeMapper.toResponseDto(employeeRepository.save(employee));
    }

    public EmployeeResponseDto deleteEmployee(Long id){
     // deleting employee record from table and if exists deleting physical file as well
        Employee employee = getEmployeeById(id);

        // deleting CV file if exists
        if (employee.getCv() != null){
            fileStorageService.deleteFile(employee.getCv().getFilePath());
        }

        employeeRepository.delete(employee);
        return  employeeMapper.toResponseDto(employee) ;
    }


    public EmployeeResponseDto deleteEmployeeCV(Long id){
        Employee employee = getEmployeeById(id);

        if (employee.getCv() == null) {
            throw new FileNotFoundException("CV not found for employee with id: " + id);
        }


        fileStorageService.deleteFile(employee.getCv().getFilePath());
        employee.setCv(null);  // Break the relationship. With orphanRemoval=true in the Entity,
                                   // this deletes the EmployeeCV record.
        return employeeMapper.toResponseDto(employeeRepository.save(employee));
    }


}
