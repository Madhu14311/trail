package com.blisssierra.hrms.service;

  
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.blisssierra.hrms.dto.AppUserRequest;
import com.blisssierra.hrms.dto.TaskAdminRequest;
import com.blisssierra.hrms.dto.TaskUserUpdateRequest;
import com.blisssierra.hrms.entity.Employee;
import com.blisssierra.hrms.entity.Task;
import com.blisssierra.hrms.repository.EmployeeRepository;
import com.blisssierra.hrms.repository.TaskRepository;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final EmployeeRepository employeeRepository;
    private final NotificationService notificationService;

    public TaskService(
            TaskRepository taskRepository,
            EmployeeRepository employeeRepository,
            NotificationService notificationService
    ) {
        this.taskRepository = taskRepository;
        this.employeeRepository = employeeRepository;
        this.notificationService = notificationService;
    }

    public List<Task> getAllTasks() {
        return taskRepository.findAllByOrderByUpdatedAtDesc().stream().map(this::enrichTask).toList();
    }

    public List<Task> getTasksByEmployeeId(String employeeId) {
        if (employeeId == null || employeeId.trim().isEmpty()) {
            return List.of();
        }
        Employee employee = employeeRepository.findByEmpId(employeeId.trim().toUpperCase())
                .orElseThrow(() -> new RuntimeException("Employee not found for employee id: " + employeeId.trim()));
        return taskRepository.findByEmployeeIdOrderByUpdatedAtDesc(employee.getId()).stream().map(this::enrichTask).toList();
    }

    public List<Employee> searchUsers(String query) {
        if (query == null || query.trim().isEmpty()) {
            return employeeRepository.findAllByOrderByNameAsc();
        }
        return employeeRepository.findTop20ByNameContainingIgnoreCaseOrEmpIdContainingIgnoreCaseOrderByNameAsc(query.trim(), query.trim());
    }

    public List<Employee> getAllUsers() {
        return employeeRepository.findAllByOrderByNameAsc();
    }

    public Employee getUserByEmployeeId(String employeeId) {
        if (employeeId == null || employeeId.trim().isEmpty()) {
            throw new RuntimeException("Employee id is required");
        }
        return employeeRepository.findByEmpId(employeeId.trim().toUpperCase())
                .orElseThrow(() -> new RuntimeException("User not found for employee id: " + employeeId.trim()));
    }

    public Employee createUser(AppUserRequest request) {
        String employeeId = request.getEmployeeId().trim().toUpperCase();
        if (employeeRepository.findByEmpId(employeeId).isPresent()) {
            throw new RuntimeException("Employee id already exists");
        }

        String fullName = request.getFullName().trim();
        Employee user = new Employee();
        user.setEmpId(employeeId);
        user.setFullName(fullName);
        user.setName(resolveDisplayName(fullName));
        user.setRole(request.getRole().trim().toUpperCase());
        user.setEmail(resolveEmail(request.getEmail(), employeeId));
        user.setDesignation(valueOrNull(request.getDesignation()));
        user.setMonthlySalary(request.getSalary() != null ? request.getSalary().doubleValue() : 0.0);
        user.setJoinDate(parseJoinDate(request.getJoinDate()));
        user.setStatus(resolveUserStatus(request.getStatus()));
        user.setVerified(false);
        user.setFaceImagePaths("");
        user.setPassword(employeeId + "@123");
        return employeeRepository.save(user);
    }

    public Employee updateUser(String employeeId, AppUserRequest request) {
        Employee user = getUserByEmployeeId(employeeId);
        String fullName = request.getFullName().trim();
        user.setName(resolveDisplayName(fullName));
        user.setFullName(fullName);
        user.setRole(request.getRole().trim().toUpperCase());
        user.setEmail(resolveEmail(request.getEmail(), user.getEmpId()));
        user.setDesignation(valueOrNull(request.getDesignation()));
        user.setMonthlySalary(request.getSalary() != null ? request.getSalary().doubleValue() : 0.0);
        user.setJoinDate(parseJoinDate(request.getJoinDate()));
        user.setStatus(resolveUserStatus(request.getStatus()));
        return employeeRepository.save(user);
    }

    public void deleteUser(String employeeId) {
        Employee user = getUserByEmployeeId(employeeId);
        employeeRepository.delete(user);
    }

    public Task createTask(TaskAdminRequest request) {
        Employee user = employeeRepository.findById(request.getAssigneeId())
                .orElseThrow(() -> new RuntimeException("Selected assignee not found in employees table"));

        Task task = new Task();
        task.setTaskCode(generateTaskCode());
        task.setTitle(request.getTitle().trim());
        task.setDescription(valueOrNull(request.getDescription()));
        task.setEmployeeId(user.getId());
        task.setDueText(valueOrNull(request.getDueText()));
        task.setPriority(normalizePriority(request.getPriority()));
        task.setStatus("todo");
        task.setProgress(0);
        task.setCommentsCount(0);
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());

        Task savedTask = enrichTask(taskRepository.save(task));
        notificationService.createForEmployee(
                user.getId(),
                "TASK_ASSIGNED",
                "New task assigned",
                savedTask.getTitle(),
                "tasks",
                savedTask.getId().toString()
        );
        return savedTask;
    }

    public Task updateTaskByAdmin(Long taskId, TaskAdminRequest request) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        Employee user = employeeRepository.findById(request.getAssigneeId())
                .orElseThrow(() -> new RuntimeException("Selected assignee not found in employees table"));

        task.setTitle(request.getTitle().trim());
        task.setDescription(valueOrNull(request.getDescription()));
        task.setEmployeeId(user.getId());
        task.setDueText(valueOrNull(request.getDueText()));
        task.setPriority(normalizePriority(request.getPriority()));
        if (request.getStatus() != null && !request.getStatus().trim().isEmpty()) {
            task.setStatus(normalizeStatus(request.getStatus()));
        }
        task.setUpdatedAt(LocalDateTime.now());

        Task savedTask = enrichTask(taskRepository.save(task));
        notificationService.createForEmployee(
                user.getId(),
                "TASK_UPDATED",
                "Task updated",
                savedTask.getTitle(),
                "tasks",
                savedTask.getId().toString()
        );
        return savedTask;
    }

    public Task updateTaskByUser(Long taskId, TaskUserUpdateRequest request) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        task.setStatus(normalizeStatus(request.getStatus()));
        task.setPriority(normalizePriority(request.getPriority()));
        task.setProgress(request.getProgress());

        if (request.getAddComment() != null && !request.getAddComment().trim().isEmpty()) {
            task.setCommentsCount(task.getCommentsCount() + 1);
        }

        task.setUpdatedAt(LocalDateTime.now());
        Task savedTask = enrichTask(taskRepository.save(task));
        Employee employee = employeeRepository.findById(task.getEmployeeId()).orElse(null);
        String employeeName = employee == null
                ? "An employee"
                : (employee.getFullName() != null ? employee.getFullName() : employee.getName());
        notificationService.createForAdmin(
                "TASK_PROGRESS",
                "Task updated",
                employeeName + " updated task " + savedTask.getTitle(),
                "adminTask",
                savedTask.getId().toString()
        );
        return savedTask;
    }

    public void deleteTask(Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        taskRepository.delete(task);
    }

    private String valueOrNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }

    private String normalizePriority(String priority) {
        String p = priority == null ? "medium" : priority.trim().toLowerCase();
        if (!List.of("low", "medium", "high", "urgent").contains(p)) {
            return "medium";
        }
        return p;
    }

    private String normalizeStatus(String status) {
        String s = status == null ? "todo" : status.trim().toLowerCase();
        if (!List.of("todo", "in-progress", "review", "done").contains(s)) {
            return "todo";
        }
        return s;
    }

    private String generateTaskCode() {
        return "T" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }

    private String resolveEmail(String email, String employeeId) {
        if (email != null && !email.trim().isEmpty()) {
            return email.trim();
        }
        return employeeId.trim().toLowerCase() + "@nhrms.local";
    }

    private String resolveDisplayName(String fullName) {
        return fullName == null ? "" : fullName.trim();
    }

    private String resolveUserStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return "ACTIVE";
        }
        return status.trim().toUpperCase();
    }

    private LocalDate parseJoinDate(String joinDate) {
        if (joinDate == null || joinDate.trim().isEmpty()) {
            return null;
        }
        String value = joinDate.trim();
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException ignored) {
        }
        try {
            return LocalDate.parse(value, DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.ENGLISH));
        } catch (DateTimeParseException ex) {
            throw new RuntimeException("Join date must be in YYYY-MM-DD format");
        }
    }

    private Task enrichTask(Task task) {
        Employee employee = employeeRepository.findById(task.getEmployeeId()).orElse(null);
        task.setAssigneeId(task.getEmployeeId());
        if (employee != null) {
            task.setAssigneeName(employee.getFullName() != null ? employee.getFullName() : employee.getName());
            task.setAssigneeEmployeeId(employee.getEmpId());
        } else {
            task.setAssigneeName("Unknown");
            task.setAssigneeEmployeeId("");
        }
        return task;
    }
}

