package com.blisssierra.hrms.dto;

 
public class UserOptionDto {
    private Long id;
    private String employeeId;
    private String name;

    public UserOptionDto() {}

    public UserOptionDto(Long id, String employeeId, String name) {
        this.id = id;
        this.employeeId = employeeId;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public String getName() {
        return name;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public void setName(String name) {
        this.name = name;
    }
}
