package com.dailycodework.QuizeMaster.security;

import com.dailycodework.QuizeMaster.dto.CategoryRequest;
import com.dailycodework.QuizeMaster.entity.Role;
import com.dailycodework.QuizeMaster.entity.User;
import com.dailycodework.QuizeMaster.entity.UserStatus;
import com.dailycodework.QuizeMaster.repository.CategoryRepository;
import com.dailycodework.QuizeMaster.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class SecurityAuthorizationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    private String adminToken;
    private String studentToken;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();

        userRepository.deleteAll();
        categoryRepository.deleteAll();

        // 1. Create ADMIN User
        User admin = User.builder()
                .name("Admin User")
                .email("admin@quizmaster.com")
                .password(passwordEncoder.encode("admin123"))
                .role(Role.ADMIN)
                .status(UserStatus.ACTIVE)
                .build();
        User savedAdmin = userRepository.save(admin);
        adminToken = jwtService.generateToken(savedAdmin);

        // 2. Create STUDENT User
        User student = User.builder()
                .name("Student User")
                .email("student@quizmaster.com")
                .password(passwordEncoder.encode("student123"))
                .role(Role.STUDENT)
                .status(UserStatus.ACTIVE)
                .build();
        User savedStudent = userRepository.save(student);
        studentToken = jwtService.generateToken(savedStudent);
    }

    @Test
    @DisplayName("Unauthenticated request to /api/admin/categories returns 401 Unauthorized")
    void testAdminEndpoint_WithoutToken() throws Exception {
        mockMvc.perform(get("/api/admin/categories"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @DisplayName("STUDENT token accessing /api/admin/categories returns 403 Forbidden")
    void testAdminEndpoint_WithStudentToken() throws Exception {
        mockMvc.perform(get("/api/admin/categories")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @DisplayName("ADMIN token accessing /api/admin/categories returns 200 OK")
    void testAdminEndpoint_WithAdminToken() throws Exception {
        mockMvc.perform(get("/api/admin/categories")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("ADMIN token creating category returns 201 Created")
    void testAdminCreateCategory_WithAdminToken() throws Exception {
        CategoryRequest request = CategoryRequest.builder()
                .name("Cloud Computing")
                .description("AWS, Azure, GCP")
                .build();

        mockMvc.perform(post("/api/admin/categories")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Cloud Computing"));
    }

    @Test
    @DisplayName("STUDENT token accessing /api/admin/users returns 403 Forbidden")
    void testAdminUsersEndpoint_WithStudentToken() throws Exception {
        mockMvc.perform(get("/api/admin/users")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @DisplayName("ADMIN token accessing /api/admin/users returns 200 OK")
    void testAdminUsersEndpoint_WithAdminToken() throws Exception {
        mockMvc.perform(get("/api/admin/users")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("Unauthenticated request to /api/student/quizzes returns 401 Unauthorized")
    void testStudentQuizzesEndpoint_WithoutToken() throws Exception {
        mockMvc.perform(get("/api/student/quizzes"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @DisplayName("ADMIN token accessing /api/student/quizzes returns 403 Forbidden")
    void testStudentQuizzesEndpoint_WithAdminToken() throws Exception {
        mockMvc.perform(get("/api/student/quizzes")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @DisplayName("STUDENT token accessing /api/student/quizzes returns 200 OK")
    void testStudentQuizzesEndpoint_WithStudentToken() throws Exception {
        mockMvc.perform(get("/api/student/quizzes")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("Unauthenticated request to /api/student/results/1 returns 401 Unauthorized")
    void testStudentResultsEndpoint_WithoutToken() throws Exception {
        mockMvc.perform(get("/api/student/results/1"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @DisplayName("ADMIN token accessing /api/student/results/1 returns 403 Forbidden")
    void testStudentResultsEndpoint_WithAdminToken() throws Exception {
        mockMvc.perform(get("/api/student/results/1")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @DisplayName("Unauthenticated request to /api/student/dashboard returns 401 Unauthorized")
    void testStudentDashboardEndpoint_WithoutToken() throws Exception {
        mockMvc.perform(get("/api/student/dashboard"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @DisplayName("STUDENT token accessing /api/student/dashboard returns 200 OK")
    void testStudentDashboardEndpoint_WithStudentToken() throws Exception {
        mockMvc.perform(get("/api/student/dashboard")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("Unauthenticated request to /api/student/performance returns 401 Unauthorized")
    void testStudentPerformanceEndpoint_WithoutToken() throws Exception {
        mockMvc.perform(get("/api/student/performance"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @DisplayName("STUDENT token accessing /api/student/performance returns 200 OK")
    void testStudentPerformanceEndpoint_WithStudentToken() throws Exception {
        mockMvc.perform(get("/api/student/performance")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("Unauthenticated request to /api/leaderboard returns 401 Unauthorized")
    void testLeaderboardEndpoint_WithoutToken() throws Exception {
        mockMvc.perform(get("/api/leaderboard"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @DisplayName("STUDENT token accessing /api/leaderboard returns 200 OK")
    void testLeaderboardEndpoint_WithStudentToken() throws Exception {
        mockMvc.perform(get("/api/leaderboard")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("ADMIN token accessing /api/leaderboard returns 200 OK")
    void testLeaderboardEndpoint_WithAdminToken() throws Exception {
        mockMvc.perform(get("/api/leaderboard")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("Unauthenticated request to /api/admin/dashboard returns 401 Unauthorized")
    void testAdminDashboardEndpoint_WithoutToken() throws Exception {
        mockMvc.perform(get("/api/admin/dashboard"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @DisplayName("STUDENT token accessing /api/admin/dashboard returns 403 Forbidden")
    void testAdminDashboardEndpoint_WithStudentToken() throws Exception {
        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @DisplayName("ADMIN token accessing /api/admin/dashboard returns 200 OK")
    void testAdminDashboardEndpoint_WithAdminToken() throws Exception {
        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
