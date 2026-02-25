package com.example.employees_api.entities;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "employee_cvs")
public class EmployeeCV {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cv_id;

    @Column(name = "file_name")
    private String fileName;

    @Column(name = "file_path")
    private String filePath;

    @Column(name = "content_type")
    private String contentType;

    @OneToOne(mappedBy = "cv")
    private Employee employee;
}
