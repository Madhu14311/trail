package com.blisssierra.hrms.service;

 
 
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.blisssierra.hrms.dto.MessageResponseDto;
import com.blisssierra.hrms.dto.SendMessageRequest;
import com.blisssierra.hrms.dto.UserOptionDto;
import com.blisssierra.hrms.entity.AdminMessage;
import com.blisssierra.hrms.entity.Employee;
import com.blisssierra.hrms.repository.AdminMessageRepository;
import com.blisssierra.hrms.repository.EmployeeRepository;

@Service
public class MessageService {

    private final EmployeeRepository employeeRepository;
    private final AdminMessageRepository adminMessageRepository;
    private final NotificationService notificationService;

    public MessageService(EmployeeRepository employeeRepository,
                          AdminMessageRepository adminMessageRepository,
                          NotificationService notificationService) {
        this.employeeRepository = employeeRepository;
        this.adminMessageRepository = adminMessageRepository;
        this.notificationService = notificationService;
    }

    public List<UserOptionDto> getUsers(String search) {
        List<Employee> users;
        if (search == null || search.trim().isEmpty()) {
            users = employeeRepository.findTop20ByOrderByNameAsc();
        } else {
            users = employeeRepository.findTop20ByNameContainingIgnoreCaseOrEmpIdContainingIgnoreCaseOrderByNameAsc(
                    search.trim(), search.trim());
        }

        return users.stream()
                .map(u -> new UserOptionDto(u.getId(), u.getEmpId(), u.getFullName() != null ? u.getFullName() : u.getName()))
                .toList();
    }

    public MessageResponseDto sendMessage(SendMessageRequest request) {
        if (request.getMessage() == null || request.getMessage().trim().isEmpty()) {
            throw new RuntimeException("Message is required");
        }

        List<Employee> recipients = new java.util.ArrayList<>();
        
        // Handle "send to all" case
        if (request.getSendToAll()) {
            recipients = employeeRepository.findAll().stream()
                    .filter(employee -> !"ADMIN".equalsIgnoreCase(employee.getRole()))
                    .filter(employee -> employee.getStatus() == null || "ACTIVE".equalsIgnoreCase(employee.getStatus()))
                    .toList();
        }
        // Handle single employee
        else if (request.getEmployeeId() != null && !request.getEmployeeId().trim().isEmpty()) {
            Employee employee = employeeRepository.findByEmpId(request.getEmployeeId().trim().toUpperCase())
                    .orElseThrow(() -> new RuntimeException("Employee not found for employeeId: " + request.getEmployeeId()));
            recipients.add(employee);
        }
        // Handle multiple employees
        else if (request.getEmployeeIds() != null && !request.getEmployeeIds().isEmpty()) {
            for (String empId : request.getEmployeeIds()) {
                Employee employee = employeeRepository.findByEmpId(empId.trim().toUpperCase())
                        .orElseThrow(() -> new RuntimeException("Employee not found for employeeId: " + empId));
                recipients.add(employee);
            }
        } else {
            throw new RuntimeException("At least one recipient is required");
        }

        Map<Long, Employee> uniqueRecipients = new LinkedHashMap<>();
        for (Employee recipient : recipients) {
            uniqueRecipients.put(recipient.getId(), recipient);
        }

        // Send message to all recipients
        for (Employee recipient : uniqueRecipients.values()) {
            AdminMessage adminMessage = new AdminMessage();
            adminMessage.setEmployeeId(recipient.getId());
            adminMessage.setMessageText(request.getMessage().trim());
            AdminMessage saved = adminMessageRepository.save(adminMessage);

            notificationService.createForEmployee(
                    recipient.getId(),
                    "DIRECT_MESSAGE",
                    "New admin message",
                    saved.getMessageText(),
                    "tasks",
                    saved.getId().toString()
            );
        }

        // Return response for the first recipient or generic response for bulk sends
        if (!uniqueRecipients.isEmpty()) {
            Employee firstRecipient = uniqueRecipients.values().iterator().next();
            return new MessageResponseDto(
                    0L,
                    firstRecipient.getEmpId(),
                    firstRecipient.getFullName() != null ? firstRecipient.getFullName() : firstRecipient.getName(),
                    "Message sent to " + uniqueRecipients.size() + " recipient(s)",
                    java.time.LocalDateTime.now()
            );
        }

        throw new RuntimeException("Failed to send message");
    }

    public List<MessageResponseDto> getMessagesForEmployee(String employeeId) {
        Employee employee = employeeRepository.findByEmpId(employeeId.trim().toUpperCase())
                .orElseThrow(() -> new RuntimeException("Employee not found for employeeId: " + employeeId));

        return adminMessageRepository.findByEmployeeIdOrderByCreatedAtDesc(employee.getId())
                .stream()
                .map(m -> new MessageResponseDto(
                        m.getId(),
                        employee.getEmpId(),
                        employee.getFullName() != null ? employee.getFullName() : employee.getName(),
                        m.getMessageText(),
                        m.getCreatedAt()
                ))
                .toList();
    }
}
