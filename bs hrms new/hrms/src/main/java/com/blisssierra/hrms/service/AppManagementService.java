package com.blisssierra.hrms.service;

 
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.blisssierra.hrms.dto.AddEmployeeRequest;
import com.blisssierra.hrms.entity.Employee;
import com.blisssierra.hrms.repository.EmployeeRepository;

@Service
public class AppManagementService {

    private final EmployeeRepository employeeRepository;

    public AppManagementService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Transactional
    public Employee addEmployee(AddEmployeeRequest request) {
        if (request.getEmployeeId() == null || request.getEmployeeId().trim().isEmpty()) {
            throw new RuntimeException("Employee ID is required");
        }

        if (request.getFullName() == null || request.getFullName().trim().isEmpty()) {
            throw new RuntimeException("Full Name is required");
        }

        if (request.getRole() == null || request.getRole().trim().isEmpty()) {
            throw new RuntimeException("Role is required");
        }

        String employeeId = request.getEmployeeId().trim().toUpperCase();
        if (employeeRepository.existsByEmpId(employeeId)) {
            throw new RuntimeException("Employee ID already exists");
        }

        String fullName = request.getFullName().trim();
        String email = request.getEmail() != null && !request.getEmail().trim().isEmpty()
                ? request.getEmail().trim().toLowerCase()
                : employeeId.toLowerCase() + "@nhrms.local";

        if (employeeRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }

        Employee employee = new Employee();
        employee.setName(fullName);
        employee.setFullName(fullName);
        employee.setEmail(email);
        employee.setEmpId(employeeId);
        employee.setRole(request.getRole().trim().toUpperCase());
        employee.setDesignation(
                request.getDesignation() != null && !request.getDesignation().trim().isEmpty()
                        ? request.getDesignation().trim()
                        : "Employee");
        employee.setPassword(employeeId + "@123");
        employee.setVerified(false);
        employee.setFaceImagePaths("");
        employee.setJoinDate(request.getJoinDate());
        employee.setStatus("PENDING");
        employee.setMonthlySalary(request.getSalary() != null ? request.getSalary().doubleValue() : 0.0);
        return employeeRepository.save(employee);
    }

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAllByOrderByNameAsc();
    }
}

