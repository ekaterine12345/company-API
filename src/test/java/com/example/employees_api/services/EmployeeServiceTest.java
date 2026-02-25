package com.example.employees_api.services;

import static org.junit.jupiter.api.Assertions.*;

import com.example.employees_api.dtos.*;
import com.example.employees_api.entities.Department;
import com.example.employees_api.entities.Employee;
import com.example.employees_api.entities.EmployeeCV;
import com.example.employees_api.exceptions.FileNotFoundException;
import com.example.employees_api.mapper.EmployeeMapper;
import com.example.employees_api.repositories.DepartmentRepository;
import com.example.employees_api.repositories.EmployeeRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {
    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DepartmentRepository departmentRepository;
    @Mock
    private EmployeeMapper employeeMapper;
    @Mock
    private FileStorageService fileStorageService;
    @Spy
    @InjectMocks
    private EmployeeService employeeService;

    @TempDir
    Path tempDir;

    // =================== Get All Employees  - without search ==================================================
    @Test
    void shouldReturnAllEmployeesWithoutSearch() {

        // Given
        Pageable pageable = PageRequest.of(0, 5);
        Employee employee = new Employee();

        // When
        when(employeeRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(employee)));

        when(employeeMapper.toResponseDto(employee)).thenReturn(null);

        // Then
        var result = employeeService.getAllEmployees(pageable, null);

        assertThat(result).hasSize(1);
        verify(employeeRepository).findAll(pageable);
    }

    //Get All Employees  - with search
    @Test
    void shouldReturnAllEmployeesWithSearch(){
        // Given
        Pageable pageable = PageRequest.of(0, 5);
        String search = "Jane";

        Employee employee = new Employee();
        employee.setFullName("Jane Doe");

        EmployeeResponseDto dto = new EmployeeResponseDto();
        dto.setFullName("Jane Doe");

        // When
        when(employeeRepository.findByFullName(search, pageable))
                .thenReturn(new PageImpl<>(List.of(employee)));
        when(employeeMapper.toResponseDto(employee)).thenReturn(dto);

        var result = employeeService.getAllEmployees(pageable, search);
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(dto);

        verify(employeeRepository).findByFullName(search, pageable);
        verify(employeeRepository, never()).findAll(pageable);

    }

    // =================== Get Employee By Id   ==============================================================
    @Test
    void shouldReturnEmployeeById(){
        // Given
        Long employeeId = 1L;
        Employee existingEmployee = new Employee();
        existingEmployee.setId(employeeId);
        existingEmployee.setFullName("Jane Doe");

        EmployeeResponseDto responseDto = new EmployeeResponseDto();
        responseDto.setFullName("Jane Doe");


        // When
        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(existingEmployee));
        when(employeeMapper.toResponseDto(existingEmployee)).thenReturn(responseDto);
        ApiResponse response = employeeService.getById(employeeId);
        // Then

        assertThat(response.getData()).isNotEmpty();
        assertTrue(response.getErrors().isEmpty());
        assertTrue(response.getData().containsKey("employee"));
        assertThat(response.getData().get("employee")).isEqualTo(responseDto);


        verify(employeeRepository).findById(employeeId);

    }


    @Test
    void shouldThrowIfEmployeeNotFound() {

        when(employeeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.getById(1L))
                .isInstanceOf(RuntimeException.class);
    }


    // =================== Add Employee =================================================================
    @Test
    void shouldAddEmployeeWithDepartment() throws Exception {

        // Given
        Long departmentId = 10L;

        EmployeeDto dto = new EmployeeDto("John Doe", departmentId, new Date());

        Employee employee = new Employee();
        employee.setId(1L);

        Department department = new Department();
        department.setDepartment_id(departmentId);

        EmployeeResponseDto savedDto = new EmployeeResponseDto();
        savedDto.setFullName("John Doe");

        when(employeeMapper.toEntity(dto)).thenReturn(employee);
        when(departmentRepository.findById(departmentId))
                .thenReturn(Optional.of(department));
        when(employeeRepository.save(employee)).thenReturn(employee);
        when(employeeMapper.toResponseDto(employee)).thenReturn(savedDto);

        // When
       EmployeeResponseDto response = employeeService.addEmployee(dto, null);

        // Then
        assertThat(employee.getDepartment()).isEqualTo(department);
        assertThat(response).isEqualTo(savedDto);

        verify(departmentRepository).findById(departmentId);
        verify(employeeRepository).save(employee);
    }

    @Test
    void shouldThrowIfDepartmentNotFound() {

        Long departmentId = 10L;

        EmployeeDto dto = new EmployeeDto("John Doe", departmentId, new Date());

        when(employeeMapper.toEntity(dto)).thenReturn(new Employee());
        when(departmentRepository.findById(departmentId)).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                employeeService.addEmployee(dto, null))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Department not found");

        verify(employeeRepository, never()).save(any());
    }

    @Test
    void shouldCallUpdateCvWhenCvFileProvided() throws Exception {
        // Given
        Long departmentId = 10L;
        EmployeeDto dto = new EmployeeDto("John Doe", departmentId, new Date()); // to add

        Employee employee = new Employee();
        employee.setId(1L);

        Department department = new Department();
        department.setDepartment_id(departmentId);

        EmployeeResponseDto updatedDto = new EmployeeResponseDto();
        updatedDto.setFullName("John Doe");

        MultipartFile file = mock(MultipartFile.class);  // to add
        when(file.isEmpty()).thenReturn(false);


        when(departmentRepository.findById(departmentId))
                .thenReturn(Optional.of(department));
        when(employeeMapper.toEntity(dto)).thenReturn(employee);

        when(employeeRepository.save(employee)).thenReturn(employee);

        doReturn(updatedDto)
                .when(employeeService)
                .updateCv(1L, file);

        // When
        EmployeeResponseDto result = employeeService.addEmployee(dto, file);

        // Then
        assertThat(result).isEqualTo(updatedDto);
        verify(employeeService).updateCv(1L, file);
    }


    // =================== updateCv  =================================================================
    @Test
    void shouldThrowIfFileIsNull() {
        // Given
        Long employeeId = 1L;

        Employee employee = new Employee();
        employee.setId(employeeId);

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));

        // When, Then
        assertThatThrownBy(() ->
                employeeService.updateCv(employeeId, null))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("CV file is required");
    }

    @Test
    void shouldCreateNewCvIfNotExists() throws Exception {

        Long employeeId = 1L;

        Employee employee = new Employee();
        employee.setId(employeeId);
        employee.setCv(null); // important - my employee yet does not have a CV

        MultipartFile file = mock(MultipartFile.class);

        when(file.isEmpty()).thenReturn(false);
        when(file.getOriginalFilename()).thenReturn("cv.pdf");
        when(file.getContentType()).thenReturn("application/pdf");

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));

        when(fileStorageService.saveCvFile(employeeId, file)).thenReturn("path/cv.pdf");

        EmployeeResponseDto dto = new EmployeeResponseDto();
        when(employeeRepository.save(employee)).thenReturn(employee);
        when(employeeMapper.toResponseDto(employee)).thenReturn(dto);

        // When
        EmployeeResponseDto result = employeeService.updateCv(employeeId, file);

        // Then
        assertThat(employee.getCv()).isNotNull();
        verify(fileStorageService, never()).deleteFile(any());
        verify(fileStorageService).saveCvFile(employeeId, file);
        verify(employeeRepository).save(employee);
    }

    @Test
    void shouldReplaceExistingCv() throws Exception {
        // Given
        Long employeeId = 1L;

        Employee employee = new Employee();
        employee.setId(employeeId);

        EmployeeCV existingCv = new EmployeeCV();
        existingCv.setFilePath("old/path.pdf");

        employee.setCv(existingCv);

        MultipartFile file = mock(MultipartFile.class);

        when(file.isEmpty()).thenReturn(false);
        when(file.getOriginalFilename()).thenReturn("new_cv.pdf");
        when(file.getContentType()).thenReturn("application/pdf");

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));

        when(fileStorageService.saveCvFile(employeeId, file)).thenReturn("new/path.pdf");

        EmployeeResponseDto dto = new EmployeeResponseDto();
        when(employeeRepository.save(employee)).thenReturn(employee);
        when(employeeMapper.toResponseDto(employee)).thenReturn(dto);

        // When
        employeeService.updateCv(employeeId, file);

        // Then
        verify(fileStorageService).deleteFile("old/path.pdf");
        verify(fileStorageService).saveCvFile(employeeId, file);
        verify(employeeRepository).save(employee);

        assertThat(employee.getCv().getFilePath())
                .isEqualTo("new/path.pdf");
    }

    // =================== getCvResource  =================================================================
    @Test
    void shouldReturnFileDownloadDto() throws Exception {

        Long employeeId = 1L;

        Employee employee = new Employee();
        employee.setId(employeeId);

        EmployeeCV cv = new EmployeeCV();
        cv.setFilePath("path/cv.pdf");
        cv.setFileName("cv.pdf");
        cv.setContentType("application/pdf");

        employee.setCv(cv);

        Resource mockResource = mock(Resource.class);

        when(employeeRepository.findById(employeeId))
                .thenReturn(Optional.of(employee));

        when(fileStorageService.loadFileAsResource("path/cv.pdf"))
                .thenReturn(mockResource);

        // When
        FileDownloadDto result = employeeService.getCvResource(employeeId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getResource()).isEqualTo(mockResource);
        assertThat(result.getFileName()).isEqualTo("cv.pdf");
        assertThat(result.getContentType()).isEqualTo("application/pdf");

        verify(fileStorageService).loadFileAsResource("path/cv.pdf");
    }

    @Test
    void shouldThrowIfCvIsNull() throws MalformedURLException {

        Long employeeId = 1L;

        Employee employee = new Employee();
        employee.setId(employeeId);
        employee.setCv(null);

        when(employeeRepository.findById(employeeId))
                .thenReturn(Optional.of(employee));

        assertThatThrownBy(() ->
                employeeService.getCvResource(employeeId))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("CV not found for employee id: "+employeeId);

        verify(fileStorageService, never())
                .loadFileAsResource(any());
    }

    @Test
    void shouldThrowIfFilePathIsNull() throws MalformedURLException {
        // Given
        Long employeeId = 1L;
        Employee employee = new Employee();
        employee.setId(employeeId);

        EmployeeCV cv = new EmployeeCV();
        cv.setFilePath(null);

        employee.setCv(cv);

        when(employeeRepository.findById(employeeId))
                .thenReturn(Optional.of(employee));

        // When, Then
        assertThatThrownBy(() ->
                employeeService.getCvResource(employeeId))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("CV not found for employee id: " + employeeId);

        verify(fileStorageService, never()).loadFileAsResource(any());
    }

    @Test
    void shouldThrowIfEmployeeNotFoundForCvDownload() {

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.getCvResource(1L))
                .isInstanceOf(RuntimeException.class);
    }

    // =================== update employee (data only not file)  ============================================
    @Test
    void shouldUpdateEmployee() {
        // Given
        Long employeeId = 1L;

        Employee existingEmployee = new Employee();
        existingEmployee.setId(employeeId);

        EmployeeDto dto = new EmployeeDto("Updated Name", 2L, new Date());

        EmployeeResponseDto responseDto = new EmployeeResponseDto();
        responseDto.setFullName("Updated Name");

        when(employeeRepository.findById(employeeId))
                .thenReturn(Optional.of(existingEmployee));

        // mapper updates entity (void method)
        doNothing().when(employeeMapper)
                .updateEmployeeFromDto(dto, existingEmployee);

        when(employeeRepository.save(existingEmployee))
                .thenReturn(existingEmployee);

        when(employeeMapper.toResponseDto(existingEmployee))
                .thenReturn(responseDto);

        // When
        EmployeeResponseDto result = employeeService.updateEmployee(employeeId, dto);

        // Then
        assertThat(result).isEqualTo(responseDto);

        verify(employeeMapper).updateEmployeeFromDto(dto, existingEmployee);
        verify(employeeRepository).save(existingEmployee);
    }

    @Test
    void shouldThrowIfEmployeeNotFoundForUpdate() {

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                employeeService.updateEmployee(1L, new EmployeeDto()))
                .isInstanceOf(EntityNotFoundException.class);
    }
    // =================== delete employee (delete employee + cv file)  ======================================
    @Test
    void shouldDeleteEmployeeWithoutCv() {
        // Given
        Long employeeId = 1L;

        Employee employee = new Employee();
        employee.setId(employeeId);
        employee.setCv(null);

        EmployeeResponseDto responseDto = new EmployeeResponseDto();

        when(employeeRepository.findById(employeeId))
                .thenReturn(Optional.of(employee));

        when(employeeMapper.toResponseDto(employee))
                .thenReturn(responseDto);

        // When
        EmployeeResponseDto result = employeeService.deleteEmployee(employeeId);

        // Then
        assertThat(result).isEqualTo(responseDto);

        verify(fileStorageService, never())
                .deleteFile(any());

        verify(employeeRepository)
                .delete(employee);
    }

    @Test
    void shouldDeleteEmployeeAndPhysicalFileIfCvExists() {
        // Given
        Long employeeId = 1L;

        Employee employee = new Employee();
        employee.setId(employeeId);

        EmployeeCV cv = new EmployeeCV();
        cv.setFilePath("path/cv.pdf");

        employee.setCv(cv);

        EmployeeResponseDto responseDto = new EmployeeResponseDto();

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));

        when(employeeMapper.toResponseDto(employee))
                .thenReturn(responseDto);

        // When
        EmployeeResponseDto result = employeeService.deleteEmployee(employeeId);

        // Then
        verify(fileStorageService).deleteFile("path/cv.pdf");
        verify(employeeRepository).delete(employee);
        assertThat(result).isEqualTo(responseDto);
    }

    @Test
    void shouldThrowIfEmployeeNotFoundForDelete() {

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                employeeService.deleteEmployee(1L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    // ============== delete employee CV (not employee, just cv file)  ======================================
    @Test
    void shouldDeleteEmployeeCvSuccessfully() {
        // Given
        Long employeeId = 1L;
        Employee employee = new Employee();
        employee.setId(employeeId);

        EmployeeCV cv = new EmployeeCV();
        cv.setFilePath("path/cv.pdf");
        employee.setCv(cv);

        EmployeeResponseDto responseDto = new EmployeeResponseDto();

        when(employeeRepository.findById(employeeId))
                .thenReturn(Optional.of(employee));

        when(employeeRepository.save(employee)).thenReturn(employee);
        when(employeeMapper.toResponseDto(employee)).thenReturn(responseDto);

        // When
        EmployeeResponseDto result = employeeService.deleteEmployeeCV(employeeId);

        // Then
        verify(fileStorageService).deleteFile("path/cv.pdf");
        assertThat(employee.getCv()).isNull(); // relationship broken
        verify(employeeRepository).save(employee);  // employee saved
        assertThat(result).isEqualTo(responseDto);
    }

    @Test
    void shouldThrowIfEmployeeHasNoCv(){
        // Given
        Long employeeId = 1L;
        Employee employee = new Employee();
        employee.setId(employeeId);
        employee.setCv(null);

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));

        // When, Then
        assertThatThrownBy(() ->
                employeeService.deleteEmployeeCV(employeeId))
                .isInstanceOf(FileNotFoundException.class)
                .hasMessage("CV not found for employee with id: " + employeeId);
        verify(fileStorageService, never()).deleteFile(any());
        verify(employeeRepository, never()).save(any());
    }

    @Test
    void shouldThrowIfEmployeeNotFoundForDeleteCV() {

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.empty());

        // When, Then
        assertThatThrownBy(() ->
                employeeService.deleteEmployeeCV(1L))
                .isInstanceOf(EntityNotFoundException.class);
        verify(fileStorageService, never()).deleteFile(any());
        verify(employeeRepository, never()).save(any());
    }
}