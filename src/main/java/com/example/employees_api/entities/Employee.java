package com.example.employees_api.entities;

import com.example.employees_api.dtos.EmployeeDto;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "employees")
public class Employee extends BaseEntity<Long> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(name = "joining_date", nullable = false)
    private Date joiningDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "cv_id")
    private EmployeeCV cv;



    public Employee(Long employee_id, String fullName, Department department, Date joiningDate) {
        this.id = employee_id;
        this.fullName = fullName;
        this.department = department;
        this.joiningDate = joiningDate;
    }


}
