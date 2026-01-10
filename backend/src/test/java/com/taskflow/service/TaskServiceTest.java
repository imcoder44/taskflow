package com.taskflow.service;

import com.taskflow.dto.request.TaskRequest;
import com.taskflow.dto.response.PagedResponse;
import com.taskflow.dto.response.TaskResponse;
import com.taskflow.entity.Task;
import com.taskflow.entity.TaskPriority;
import com.taskflow.entity.TaskStatus;
import com.taskflow.entity.User;
import com.taskflow.exception.AccessDeniedException;
import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.repository.TaskRepository;
import com.taskflow.repository.UserRepository;
import com.taskflow.security.CustomUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private TaskService taskService;

    private User user;
    private Task task;
    private TaskRequest taskRequest;
    private CustomUserDetails userDetails;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .password("password")
                .fullName("Test User")
                .roles(new HashSet<>())
                .isActive(true)
                .build();

        task = Task.builder()
                .id(1L)
                .title("Test Task")
                .description("Test Description")
                .status(TaskStatus.TODO)
                .priority(TaskPriority.HIGH)
                .user(user)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        taskRequest = new TaskRequest();
        taskRequest.setTitle("Test Task");
        taskRequest.setDescription("Test Description");
        taskRequest.setStatus(TaskStatus.TODO);
        taskRequest.setPriority(TaskPriority.HIGH);

        userDetails = CustomUserDetails.build(user);
    }

    private void setupSecurityContext() {
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
    }

    @Test
    @DisplayName("Should create task successfully")
    void shouldCreateTaskSuccessfully() {
        setupSecurityContext();
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        TaskResponse response = taskService.createTask(taskRequest);

        assertNotNull(response);
        assertEquals("Test Task", response.getTitle());
        assertEquals(TaskStatus.TODO, response.getStatus());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    @DisplayName("Should get task by ID successfully")
    void shouldGetTaskByIdSuccessfully() {
        setupSecurityContext();
        when(taskRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(task));

        TaskResponse response = taskService.getTaskById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Test Task", response.getTitle());
    }

    @Test
    @DisplayName("Should throw exception when task not found")
    void shouldThrowExceptionWhenTaskNotFound() {
        setupSecurityContext();
        when(taskRepository.findByIdAndUserId(999L, 1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, 
                () -> taskService.getTaskById(999L));
    }

    @Test
    @DisplayName("Should get all tasks with pagination")
    void shouldGetAllTasksWithPagination() {
        setupSecurityContext();
        Page<Task> taskPage = new PageImpl<>(List.of(task));
        when(taskRepository.findByUserId(eq(1L), any(Pageable.class))).thenReturn(taskPage);

        PagedResponse<TaskResponse> response = taskService.getAllTasks(0, 10, "createdAt", "desc");

        assertNotNull(response);
        assertEquals(1, response.getContent().size());
        assertEquals("Test Task", response.getContent().get(0).getTitle());
    }

    @Test
    @DisplayName("Should update task successfully")
    void shouldUpdateTaskSuccessfully() {
        setupSecurityContext();
        when(taskRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        TaskRequest updateRequest = new TaskRequest();
        updateRequest.setTitle("Updated Task");
        updateRequest.setDescription("Updated Description");
        updateRequest.setStatus(TaskStatus.IN_PROGRESS);
        updateRequest.setPriority(TaskPriority.LOW);

        TaskResponse response = taskService.updateTask(1L, updateRequest);

        assertNotNull(response);
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    @DisplayName("Should delete task successfully")
    void shouldDeleteTaskSuccessfully() {
        setupSecurityContext();
        when(taskRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(task));
        doNothing().when(taskRepository).delete(task);

        assertDoesNotThrow(() -> taskService.deleteTask(1L));
        verify(taskRepository, times(1)).delete(task);
    }

    @Test
    @DisplayName("Should get task statistics")
    void shouldGetTaskStatistics() {
        setupSecurityContext();
        when(taskRepository.countByUserIdAndStatus(eq(1L), eq(TaskStatus.TODO))).thenReturn(5L);
        when(taskRepository.countByUserIdAndStatus(eq(1L), eq(TaskStatus.IN_PROGRESS))).thenReturn(3L);
        when(taskRepository.countByUserIdAndStatus(eq(1L), eq(TaskStatus.COMPLETED))).thenReturn(10L);
        when(taskRepository.countByUserIdAndStatus(eq(1L), eq(TaskStatus.ON_HOLD))).thenReturn(2L);

        Map<String, Long> stats = taskService.getTaskStats();

        assertNotNull(stats);
        assertEquals(5L, stats.get("TODO"));
        assertEquals(3L, stats.get("IN_PROGRESS"));
        assertEquals(10L, stats.get("COMPLETED"));
    }

    @Test
    @DisplayName("Should search tasks successfully")
    void shouldSearchTasksSuccessfully() {
        setupSecurityContext();
        Page<Task> taskPage = new PageImpl<>(List.of(task));
        when(taskRepository.searchByTitle(eq(1L), eq("Test"), any(Pageable.class))).thenReturn(taskPage);

        PagedResponse<TaskResponse> response = taskService.searchTasks("Test", 0, 10);

        assertNotNull(response);
        assertEquals(1, response.getContent().size());
    }

    @Test
    @DisplayName("Should throw exception when accessing another user's task")
    void shouldThrowExceptionWhenAccessingOtherUserTask() {
        // When user 1 tries to access a task that doesn't belong to them,
        // findByIdAndUserId returns empty (task not found for this user)
        setupSecurityContext();
        when(taskRepository.findByIdAndUserId(2L, 1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, 
                () -> taskService.getTaskById(2L));
    }
}
