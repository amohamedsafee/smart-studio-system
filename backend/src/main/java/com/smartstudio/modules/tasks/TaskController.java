package com.smartstudio.modules.tasks;

import com.smartstudio.core.exception.ResourceNotFoundException;
import com.smartstudio.core.security.AccountPrincipal;
import com.smartstudio.modules.accounts.Role;
import com.smartstudio.modules.bookings.Booking;
import com.smartstudio.modules.bookings.BookingRepository;
import com.smartstudio.modules.staff.StaffProfileRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Service
class TaskService {

    private final JobTaskRepository taskRepository;
    private final BookingRepository bookingRepository;
    private final StaffProfileRepository staffRepository;

    TaskService(JobTaskRepository taskRepository, BookingRepository bookingRepository, StaffProfileRepository staffRepository) {
        this.taskRepository = taskRepository;
        this.bookingRepository = bookingRepository;
        this.staffRepository = staffRepository;
    }

    @Transactional(readOnly = true)
    public List<TaskDto> listForBooking(Long bookingId) {
        return taskRepository.findByBookingIdWithDetails(bookingId).stream().map(TaskDto::from).toList();
    }

    @Transactional(readOnly = true)
    public List<TaskDto> listMyTasks(Long accountId) {
        return taskRepository.findMyTasks(accountId).stream().map(TaskDto::from).toList();
    }

    @Transactional
    public TaskDto create(Long bookingId, CreateTaskRequest req) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        JobTask task = new JobTask();
        task.setBooking(booking);
        task.setTaskName(req.taskName().trim());
        task.setPhase(req.phase());
        task.setDueAt(req.dueAt());
        task.setPriority(req.priority() != null ? req.priority() : TaskPriority.MEDIUM);
        task.setStatus(TaskStatus.TODO);
        if (req.assignedStaffId() != null) {
            task.setAssignedStaff(staffRepository.findById(req.assignedStaffId())
                    .orElseThrow(() -> new ResourceNotFoundException("Staff profile not found")));
        }
        return TaskDto.from(taskRepository.save(task));
    }

    @Transactional
    public TaskDto updateStatus(Long taskId, TaskStatus status, AccountPrincipal principal) {
        JobTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        boolean isAdmin = principal.getRole() == Role.ADMIN || principal.getRole() == Role.RECEPTIONIST;
        boolean isAssignee = task.getAssignedStaff() != null
                && task.getAssignedStaff().getAccount().getAccountId().equals(principal.getAccountId());
        if (!isAdmin && !isAssignee) {
            throw new AccessDeniedException("Only the assignee or admin can update this task");
        }
        task.setStatus(status);
        return TaskDto.from(taskRepository.save(task));
    }

    record CreateTaskRequest(
            Long assignedStaffId,
            @NotBlank String taskName,
            @NotNull TaskPhase phase,
            LocalDateTime dueAt,
            TaskPriority priority
    ) {}

    record UpdateTaskStatusRequest(@NotNull TaskStatus status) {}

    record TaskDto(
            Long taskId,
            Long bookingId,
            String bookingRef,
            Long assignedStaffId,
            String assigneeName,
            String taskName,
            TaskPhase phase,
            LocalDateTime dueAt,
            TaskPriority priority,
            TaskStatus status
    ) {
        static TaskDto from(JobTask t) {
            return new TaskDto(
                    t.getTaskId(),
                    t.getBooking().getBookingId(),
                    t.getBooking().getReferenceCode(),
                    t.getAssignedStaff() != null ? t.getAssignedStaff().getStaffId() : null,
                    t.getAssignedStaff() != null ? t.getAssignedStaff().getAccount().getFullName() : "Unassigned",
                    t.getTaskName(),
                    t.getPhase(),
                    t.getDueAt(),
                    t.getPriority(),
                    t.getStatus()
            );
        }
    }
}

@RestController
@RequestMapping("/api")
@PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','PHOTOGRAPHER','VIDEOGRAPHER','EDITOR','ACCOUNTANT')")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/bookings/{bookingId}/tasks")
    public ResponseEntity<List<TaskService.TaskDto>> listForBooking(@PathVariable Long bookingId) {
        return ResponseEntity.ok(taskService.listForBooking(bookingId));
    }

    @PostMapping("/bookings/{bookingId}/tasks")
    public ResponseEntity<TaskService.TaskDto> create(
            @PathVariable Long bookingId,
            @Valid @RequestBody TaskService.CreateTaskRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(taskService.create(bookingId, request));
    }

    @GetMapping("/tasks/me")
    public ResponseEntity<List<TaskService.TaskDto>> myTasks(@AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.ok(taskService.listMyTasks(principal.getAccountId()));
    }

    @PatchMapping("/tasks/{id}")
    public ResponseEntity<TaskService.TaskDto> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody TaskService.UpdateTaskStatusRequest request,
            @AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.ok(taskService.updateStatus(id, request.status(), principal));
    }
}
