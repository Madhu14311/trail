package com.blisssierra.hrms.dto;


import java.math.BigDecimal;
import java.time.LocalDate;

public class AddEmployeeRequest {
    private String employeeId;
    private String fullName;
    private String email;
    private String role;
    private String designation;
    private BigDecimal salary;
    private LocalDate joinDate;

    public String getEmployeeId() {return employeeId;}
    public String getFullName() {return fullName;}
    public String getEmail() {return email;}
    public String getRole() {return role;}
    public String getDesignation() {return designation;}
    public BigDecimal getSalary() {return salary;}
    public LocalDate getJoinDate() {return joinDate;}  
    
    public void setEmployeeId(String employeeId) {this.employeeId =employeeId;}
    public void setFullName(String fullName) {this.fullName =fullName;}
    public void setEmail(String email) {this.email =email;}
    public void setRole(String role) {this.role =role;}
    public void setDesignation(String designation) {this.designation =designation;}
    public void setSalary(BigDecimal salary) {this.salary =salary;}
    public void setJoinDate(LocalDate joinDate) {this.joinDate =joinDate;}
}
