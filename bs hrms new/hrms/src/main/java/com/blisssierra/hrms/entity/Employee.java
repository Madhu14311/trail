package com.blisssierra.hrms.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@Entity
@Table(name = "employees")
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "full_name", length = 120)
    private String fullName;

    @Column(name = "role", length = 30)
    private String role;

    @Column(name = "emp_id", nullable = false, unique = true)
    private String empId;

    @Column(nullable = false)
    private String designation;

    @Column(nullable = false)
    private String password;

    @Column(name = "face_image_paths", columnDefinition = "TEXT")
    private String faceImagePaths;

    @Column(name = "is_verified", nullable = false)
    private boolean verified = false;

    @Column(name = "emp_code")
    private String empCode;

    @Column(name = "join_date")
    private LocalDate joinDate;

    @Column(name = "status", length = 30)
    private String status;

    @Column(name = "monthly_salary")
    private double monthlySalary;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (fullName == null || fullName.isBlank()) {
            fullName = name;
        }
        if (status == null || status.isBlank()) {
            status = verified ? "ACTIVE" : "PENDING";
        }
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        if (fullName == null || fullName.isBlank()) {
            fullName = name;
        }
        updatedAt = LocalDateTime.now();
    }

    @JsonProperty("employeeId")
    public String getEmployeeId() {
        return empId;
    }

    @JsonProperty("salary")
    public double getSalary() {
        return monthlySalary;
    }
}
