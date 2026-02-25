package com.example.employees_api.controllers;

import com.example.employees_api.dtos.ApiResponse;
import com.example.employees_api.dtos.EmployeeDto;
import com.example.employees_api.dtos.EmployeeResponseDto;
import com.example.employees_api.dtos.FileDownloadDto;
import com.example.employees_api.entities.Employee;
import com.example.employees_api.services.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/employee")
public class EmployeeController {
    private final EmployeeService employeeService;

    @Autowired
    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public ApiResponse gelAllEmployees(@RequestParam(required = false, defaultValue = "1") int pageNo,
                                       @RequestParam(required = false, defaultValue = "5") int pageSize,
                                       @RequestParam(required = false, defaultValue = "id") String sortBy,
                                       @RequestParam(required = false, defaultValue = "ASC") String sortDir,
                                       @RequestParam(required = false) String search){

        Sort sort = sortDir.equalsIgnoreCase("ASC")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();


      List<EmployeeResponseDto> employees =
              employeeService.getAllEmployees(PageRequest.of(pageNo-1, pageSize, sort), search);

        return new ApiResponse("employees", employees);
    }

    @GetMapping("/{id}/cv")
    public ResponseEntity<Resource> downloadCv(@PathVariable Long id) throws MalformedURLException {

        FileDownloadDto cvData = employeeService.getCvResource(id);


        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + cvData.getFileName() + "\"")
                .contentType(MediaType.parseMediaType(cvData.getContentType()))
                .body(cvData.getResource());
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse addEmployee( @RequestPart(value = "employeeDto", required = true) @Valid EmployeeDto employeeDto,
                                @RequestPart(value = "cv", required = false) MultipartFile cvFile) throws IOException {

        System.out.println("employeeDto " + employeeDto);
        EmployeeResponseDto insertedEmployee = employeeService.addEmployee(employeeDto, cvFile);

       return new ApiResponse("employee", insertedEmployee);
    }

    @PostMapping
    public ApiResponse addEmployee(@RequestBody @Valid EmployeeDto employeeDto) throws IOException {
        EmployeeResponseDto insertedEmployee = employeeService.addEmployee(employeeDto, null);
        return new ApiResponse("employee", insertedEmployee);
    }

    @PatchMapping(value = "/{id}/cv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse uploadOrReplaceCv(@PathVariable Long id, @RequestPart("cv") MultipartFile cvFile
    ) throws IOException {

        System.out.println("uploadOrReplaceCv" + cvFile.getContentType());
        return new ApiResponse("employee", employeeService.updateCv(id, cvFile));
    }

    @PutMapping("/{id}")
    public ApiResponse updateEmployee(@PathVariable Long id, @RequestBody EmployeeDto dto
    ) {
        return new ApiResponse("employee", employeeService.updateEmployee(id, dto)) ;
    }

    @DeleteMapping("/{id}")
    public ApiResponse deleteEmployee(@PathVariable Long id){
        return  new ApiResponse("deleted employee",employeeService.deleteEmployee(id));
    }

    @DeleteMapping("/{id}/cv")
    public ApiResponse deleteCv(@PathVariable Long id) {
        return new ApiResponse("employee",  employeeService.deleteEmployeeCV(id)); //  employeeRepository.save(employee);
    }
}
