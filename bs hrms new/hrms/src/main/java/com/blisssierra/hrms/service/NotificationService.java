package com.blisssierra.hrms.service;

import com.blisssierra.hrms.dto.NotificationResponseDto;
import com.blisssierra.hrms.entity.AppNotification;
import com.blisssierra.hrms.entity.Employee;
import com.blisssierra.hrms.repository.AppNotificationRepository;
import com.blisssierra.hrms.repository.AppUserRepository;
import com.blisssierra.hrms.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    private static final String ROLE_ADMIN = "ADMIN";
    private static final String ROLE_USER = "USER";

    private final AppNotificationRepository appNotificationRepository;
    private final AppUserRepository appUserRepository;
    private final EmployeeRepository employeeRepository;

    public NotificationService(
            AppNotificationRepository appNotificationRepository,
            AppUserRepository appUserRepository,
            EmployeeRepository employeeRepository
    ) {
        this.appNotificationRepository = appNotificationRepository;
        this.appUserRepository = appUserRepository;
        this.employeeRepository = employeeRepository;
    }

    public void createForEmployee(
            Long employeeId,
            String notificationType,
            String title,
            String messageText,
            String targetScreen,
            String targetReference
    ) {
        AppNotification notification = new AppNotification();
        notification.setRecipientRole(ROLE_USER);
        notification.setRecipientEmployeeId(employeeId);
        notification.setNotificationType(notificationType);
        notification.setTitle(title);
        notification.setMessageText(messageText);
        notification.setTargetScreen(targetScreen);
        notification.setTargetReference(targetReference);
        appNotificationRepository.save(notification);
    }

    public void createForAdmin(
            String notificationType,
            String title,
            String messageText,
            String targetScreen,
            String targetReference
    ) {
        AppNotification notification = new AppNotification();
        notification.setRecipientRole(ROLE_ADMIN);
        notification.setRecipientEmployeeId(null);
        notification.setNotificationType(notificationType);
        notification.setTitle(title);
        notification.setMessageText(messageText);
        notification.setTargetScreen(targetScreen);
        notification.setTargetReference(targetReference);
        appNotificationRepository.save(notification);
    }

    public List<NotificationResponseDto> getUserNotifications(Long employeeId) {
        return appNotificationRepository
                .findByRecipientRoleAndRecipientEmployeeIdOrderByCreatedAtDesc(ROLE_USER, employeeId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    public List<NotificationResponseDto> getAdminNotifications() {
        return appNotificationRepository.findByRecipientRoleOrderByCreatedAtDesc(ROLE_ADMIN)
                .stream()
                .map(this::toDto)
                .toList();
    }

    public NotificationResponseDto markAsRead(Long notificationId) {
        AppNotification notification = appNotificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        notification.setIsRead(true);
        return toDto(appNotificationRepository.save(notification));
    }

    public NotificationResponseDto approveSignupRequest(Long notificationId) {
        AppNotification notification = appNotificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        String empId = notification.getTargetReference();
        if (empId == null || empId.trim().isEmpty()) {
            throw new RuntimeException("Notification does not contain an employee reference");
        }

        Employee employee = employeeRepository.findByEmpId(empId.trim().toUpperCase())
                .orElseThrow(() -> new RuntimeException("Employee not found for employee id: " + empId));

        employee.setStatus("ACTIVE");
        employee.setVerified(true);
        employeeRepository.save(employee);
        syncAppUserStatus(employee.getEmpId(), "ACTIVE");

        notification.setIsRead(true);
        notification.setTitle("Signup approved");
        notification.setMessageText("Signup approved for " + employee.getEmpId() + " - " + employee.getName());
        notification.setNotificationType("SIGNUP_APPROVED");
        notification.setTargetScreen("adminEmployees");
        appNotificationRepository.save(notification);

        createForEmployee(
                employee.getId(),
                "SIGNUP_APPROVED",
                "Account approved",
                "Your account has been approved by admin. You can now sign in.",
                "home",
                employee.getEmpId()
        );

        return toDto(notification);
    }

    public NotificationResponseDto rejectSignupRequest(Long notificationId) {
        AppNotification notification = appNotificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        String empId = notification.getTargetReference();
        if (empId == null || empId.trim().isEmpty()) {
            throw new RuntimeException("Notification does not contain an employee reference");
        }

        Employee employee = employeeRepository.findByEmpId(empId.trim().toUpperCase())
                .orElseThrow(() -> new RuntimeException("Employee not found for employee id: " + empId));

        employee.setStatus("REJECTED");
        employeeRepository.save(employee);
        syncAppUserStatus(employee.getEmpId(), "REJECTED");

        notification.setIsRead(true);
        notification.setTitle("Signup rejected");
        notification.setMessageText("Signup rejected for " + employee.getEmpId() + " - " + employee.getName());
        notification.setNotificationType("SIGNUP_REJECTED");
        notification.setTargetScreen("adminEmployees");
        appNotificationRepository.save(notification);

        return toDto(notification);
    }

    private NotificationResponseDto toDto(AppNotification notification) {
        return new NotificationResponseDto(
                notification.getId(),
                notification.getTitle(),
                notification.getMessageText(),
                notification.getNotificationType(),
                notification.getTargetScreen(),
                notification.getTargetReference(),
                notification.getIsRead(),
                notification.getCreatedAt()
        );
    }

    private void syncAppUserStatus(String employeeId, String status) {
        appUserRepository.findByEmployeeId(employeeId)
                .ifPresent(appUser -> {
                    appUser.setStatus(status);
                    appUserRepository.save(appUser);
                });
    }
}
