package com.blisssierra.hrms.controller;

 
import com.blisssierra.hrms.dto.ApiResponse;
import com.blisssierra.hrms.dto.TaskAdminRequest;
import com.blisssierra.hrms.dto.TaskUserUpdateRequest;
import com.blisssierra.hrms.entity.Task;
import com.blisssierra.hrms.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/admin")
    public ApiResponse<List<Task>> getAllTasks() {
        return new ApiResponse<>(true, "Tasks fetched successfully", taskService.getAllTasks());
    }

    @PostMapping("/admin")
    public ApiResponse<Task> createTask(@Valid @RequestBody TaskAdminRequest request) {
        return new ApiResponse<>(true, "Task created successfully", taskService.createTask(request));
    }

    @PutMapping("/admin/{taskId}")
    public ApiResponse<Task> updateTaskByAdmin(@PathVariable Long taskId, @Valid @RequestBody TaskAdminRequest request) {
        return new ApiResponse<>(true, "Task updated successfully", taskService.updateTaskByAdmin(taskId, request));
    }

    @DeleteMapping("/admin/{taskId}")
    public ApiResponse<Void> deleteTask(@PathVariable Long taskId) {
        taskService.deleteTask(taskId);
        return new ApiResponse<>(true, "Task deleted successfully", null);
    }

    @GetMapping("/user/{employeeId}")
    public ApiResponse<List<Task>> getTasksByEmployeeId(@PathVariable String employeeId) {
        return new ApiResponse<>(true, "User tasks fetched successfully", taskService.getTasksByEmployeeId(employeeId));
    }

    @PutMapping("/user/{taskId}")
    public ApiResponse<Task> updateTaskByUser(@PathVariable Long taskId, @Valid @RequestBody TaskUserUpdateRequest request) {
        return new ApiResponse<>(true, "Task updated by user successfully", taskService.updateTaskByUser(taskId, request));
    }
}
