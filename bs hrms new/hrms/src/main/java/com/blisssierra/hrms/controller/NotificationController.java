package com.blisssierra.hrms.controller;

import com.blisssierra.hrms.dto.ApiResponse;
import com.blisssierra.hrms.dto.NotificationResponseDto;
import com.blisssierra.hrms.service.NotificationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/user/{employeeId}")
    public ApiResponse<List<NotificationResponseDto>> getUserNotifications(@PathVariable Long employeeId) {
        return new ApiResponse<>(true, "Notifications fetched successfully", notificationService.getUserNotifications(employeeId));
    }

    @GetMapping("/admin")
    public ApiResponse<List<NotificationResponseDto>> getAdminNotifications() {
        return new ApiResponse<>(true, "Notifications fetched successfully", notificationService.getAdminNotifications());
    }

    @PutMapping("/{notificationId}/read")
    public ApiResponse<NotificationResponseDto> markAsRead(@PathVariable Long notificationId) {
        return new ApiResponse<>(true, "Notification updated successfully", notificationService.markAsRead(notificationId));
    }

    @PutMapping("/admin/signup-requests/{notificationId}/approve")
    public ApiResponse<NotificationResponseDto> approveSignupRequest(@PathVariable Long notificationId) {
        return new ApiResponse<>(true, "Signup request approved successfully", notificationService.approveSignupRequest(notificationId));
    }

    @PutMapping("/admin/signup-requests/{notificationId}/reject")
    public ApiResponse<NotificationResponseDto> rejectSignupRequest(@PathVariable Long notificationId) {
        return new ApiResponse<>(true, "Signup request rejected successfully", notificationService.rejectSignupRequest(notificationId));
    }
}
