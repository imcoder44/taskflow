package com.taskflow.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskflow.dto.request.LoginRequest;
import com.taskflow.dto.request.RegisterRequest;
import com.taskflow.dto.request.TaskRequest;
import com.taskflow.entity.TaskPriority;
import com.taskflow.entity.TaskStatus;
import com.taskflow.repository.TaskRepository;
import com.taskflow.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for the complete user flow:
 * 1. Register a new user
 * 2. Login
 * 3. Create tasks
 * 4. Retrieve tasks
 * 5. Update tasks
 * 6. Delete tasks
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class UserFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskRepository taskRepository;

    private String accessToken;
    private Long createdTaskId;
    private final String TEST_USERNAME = "integrationuser";
    private final String TEST_EMAIL = "integration@example.com";
    private final String TEST_PASSWORD = "password123";

    @BeforeAll
    void cleanup() {
        // Clean up any existing test data
        taskRepository.deleteAll();
        userRepository.findByUsername(TEST_USERNAME).ifPresent(user -> {
            taskRepository.deleteAll(taskRepository.findByUserId(user.getId(), null).getContent());
            userRepository.delete(user);
        });
    }

    @Test
    @Order(1)
    @DisplayName("Step 1: Register new user")
    void shouldRegisterNewUser() throws Exception {
        RegisterRequest request = new RegisterRequest();
        request.setUsername(TEST_USERNAME);
        request.setEmail(TEST_EMAIL);
        request.setPassword(TEST_PASSWORD);
        request.setFullName("Integration Test User");

        MvcResult result = mockMvc.perform(post("/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").exists())
                .andExpect(jsonPath("$.data.refreshToken").exists())
                .andExpect(jsonPath("$.data.user.username").value(TEST_USERNAME))
                .andReturn();

        // Extract access token for subsequent requests
        String responseBody = result.getResponse().getContentAsString();
        accessToken = objectMapper.readTree(responseBody)
                .path("data").path("accessToken").asText();
    }

    @Test
    @Order(2)
    @DisplayName("Step 2: Login with registered user")
    void shouldLoginUser() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setUsernameOrEmail(TEST_USERNAME);
        request.setPassword(TEST_PASSWORD);

        MvcResult result = mockMvc.perform(post("/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").exists())
                .andReturn();

        // Update access token
        String responseBody = result.getResponse().getContentAsString();
        accessToken = objectMapper.readTree(responseBody)
                .path("data").path("accessToken").asText();
    }

    @Test
    @Order(3)
    @DisplayName("Step 3: Create a new task")
    void shouldCreateTask() throws Exception {
        TaskRequest request = new TaskRequest();
        request.setTitle("Integration Test Task");
        request.setDescription("This task was created during integration testing");
        request.setStatus(TaskStatus.TODO);
        request.setPriority(TaskPriority.HIGH);

        MvcResult result = mockMvc.perform(post("/v1/tasks")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.title").value("Integration Test Task"))
                .andExpect(jsonPath("$.data.status").value("TODO"))
                .andReturn();

        // Extract created task ID
        String responseBody = result.getResponse().getContentAsString();
        createdTaskId = objectMapper.readTree(responseBody)
                .path("data").path("id").asLong();
    }

    @Test
    @Order(4)
    @DisplayName("Step 4: Get all tasks")
    void shouldGetAllTasks() throws Exception {
        mockMvc.perform(get("/v1/tasks")
                        .header("Authorization", "Bearer " + accessToken)
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content").isArray())
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    @Order(5)
    @DisplayName("Step 5: Get task by ID")
    void shouldGetTaskById() throws Exception {
        mockMvc.perform(get("/v1/tasks/" + createdTaskId)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(createdTaskId))
                .andExpect(jsonPath("$.data.title").value("Integration Test Task"));
    }

    @Test
    @Order(6)
    @DisplayName("Step 6: Update task")
    void shouldUpdateTask() throws Exception {
        TaskRequest updateRequest = new TaskRequest();
        updateRequest.setTitle("Updated Integration Task");
        updateRequest.setDescription("This task was updated during integration testing");
        updateRequest.setStatus(TaskStatus.IN_PROGRESS);
        updateRequest.setPriority(TaskPriority.MEDIUM);

        mockMvc.perform(put("/v1/tasks/" + createdTaskId)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.title").value("Updated Integration Task"))
                .andExpect(jsonPath("$.data.status").value("IN_PROGRESS"));
    }

    @Test
    @Order(7)
    @DisplayName("Step 7: Search tasks")
    void shouldSearchTasks() throws Exception {
        mockMvc.perform(get("/v1/tasks/search")
                        .header("Authorization", "Bearer " + accessToken)
                        .param("keyword", "Integration")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].title").value("Updated Integration Task"));
    }

    @Test
    @Order(8)
    @DisplayName("Step 8: Get task statistics")
    void shouldGetTaskStats() throws Exception {
        mockMvc.perform(get("/v1/tasks/stats")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.IN_PROGRESS").value(1));
    }

    @Test
    @Order(9)
    @DisplayName("Step 9: Delete task")
    void shouldDeleteTask() throws Exception {
        mockMvc.perform(delete("/v1/tasks/" + createdTaskId)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Task deleted successfully"));
    }

    @Test
    @Order(10)
    @DisplayName("Step 10: Verify task is deleted")
    void shouldNotFindDeletedTask() throws Exception {
        mockMvc.perform(get("/v1/tasks/" + createdTaskId)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isNotFound());
    }
}
