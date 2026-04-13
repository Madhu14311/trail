package com.blisssierra.hrms.dto;

import java.util.List;

public class SendMessageRequest {
    private String employeeId;
    private List<String> employeeIds;
    private String message;
    private Boolean sendToAll;

    public SendMessageRequest() {}

    public String getEmployeeId() {
        return employeeId;
    }

    public List<String> getEmployeeIds() {
        return employeeIds;
    }

    public String getMessage() {
        return message;
    }

    public boolean getSendToAll() {
        return sendToAll != null ? sendToAll : false;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public void setEmployeeIds(List<String> employeeIds) {
        this.employeeIds = employeeIds;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setSendToAll(Boolean sendToAll) {
        this.sendToAll = sendToAll;
    }
}
