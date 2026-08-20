package com.dailycodework.QuizeMaster.integration;

import com.dailycodework.QuizeMaster.dto.CategoryRequest;
import com.dailycodework.QuizeMaster.dto.LoginRequest;
import com.dailycodework.QuizeMaster.dto.OptionRequest;
import com.dailycodework.QuizeMaster.dto.QuestionAnswerRequest;
import com.dailycodework.QuizeMaster.dto.QuestionCreateRequest;
import com.dailycodework.QuizeMaster.dto.QuizCreateRequest;
import com.dailycodework.QuizeMaster.dto.QuizStartRequest;
import com.dailycodework.QuizeMaster.dto.QuizSubmitRequest;
import com.dailycodework.QuizeMaster.dto.RegisterRequest;
import com.dailycodework.QuizeMaster.entity.Difficulty;
import com.dailycodework.QuizeMaster.entity.Role;
import com.dailycodework.QuizeMaster.entity.User;
import com.dailycodework.QuizeMaster.entity.UserStatus;
import com.dailycodework.QuizeMaster.repository.CategoryRepository;
import com.dailycodework.QuizeMaster.repository.QuestionRepository;
import com.dailycodework.QuizeMaster.repository.QuizAttemptRepository;
import com.dailycodework.QuizeMaster.repository.QuizRepository;
import com.dailycodework.QuizeMaster.repository.UserRepository;
import com.dailycodework.QuizeMaster.security.JwtService;
import com.fasterxml.jackson.databind.JsonNode;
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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class FullBusinessLogicIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private QuizAttemptRepository quizAttemptRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    private String adminToken;
    private String studentAToken;
    private String studentBToken;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();

        quizAttemptRepository.deleteAll();
        questionRepository.deleteAll();
        quizRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();

        // 1. Create Admin
        User admin = User.builder()
                .name("System Admin")
                .email("admin@quizmaster.com")
                .password(passwordEncoder.encode("Admin@123"))
                .role(Role.ADMIN)
                .status(UserStatus.ACTIVE)
                .build();
        userRepository.save(admin);
        adminToken = jwtService.generateToken(admin);

        // 2. Create Student A
        User studentA = User.builder()
                .name("Alice Student")
                .email("alice@quizmaster.com")
                .password(passwordEncoder.encode("Password@123"))
                .role(Role.STUDENT)
                .status(UserStatus.ACTIVE)
                .build();
        userRepository.save(studentA);
        studentAToken = jwtService.generateToken(studentA);

        // 3. Create Student B
        User studentB = User.builder()
                .name("Bob Student")
                .email("bob@quizmaster.com")
                .password(passwordEncoder.encode("Password@123"))
                .role(Role.STUDENT)
                .status(UserStatus.ACTIVE)
                .build();
        userRepository.save(studentB);
        studentBToken = jwtService.generateToken(studentB);
    }

    @Test
    @DisplayName("Authentication Flow: Register, Duplicate Rejection, Login, Wrong Password")
    void testAuthenticationFlow() throws Exception {
        // 1. Register new student
        RegisterRequest registerReq = RegisterRequest.builder()
                .name("Charlie New")
                .email("charlie@quizmaster.com")
                .password("Password@123")
                .build();

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("charlie@quizmaster.com"))
                .andExpect(jsonPath("$.data.role").value("STUDENT"));

        // 2. Duplicate registration fails with 409 Conflict
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerReq)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(409));

        // 3. Login with wrong password fails with 401 Unauthorized
        LoginRequest wrongLogin = LoginRequest.builder()
                .email("charlie@quizmaster.com")
                .password("WrongPassword")
                .build();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wrongLogin)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        // 4. Login with correct password succeeds with token
        LoginRequest correctLogin = LoginRequest.builder()
                .email("charlie@quizmaster.com")
                .password("Password@123")
                .build();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(correctLogin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andExpect(jsonPath("$.data.role").value("STUDENT"));
    }

    @Test
    @DisplayName("End-to-End Flow: Admin Quiz CRUD, Question Scoring, Ownership Isolation & Security")
    void testEndToEndQuizLifecycleAndSecurity() throws Exception {
        // --- 1. Admin creates Category ---
        CategoryRequest catReq = CategoryRequest.builder()
                .name("Java Programming")
                .description("Core Java topics")
                .build();

        MvcResult catResult = mockMvc.perform(post("/api/admin/categories")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(catReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Java Programming"))
                .andReturn();

        JsonNode catNode = objectMapper.readTree(catResult.getResponse().getContentAsString());
        Long categoryId = catNode.path("data").path("id").asLong();

        // Duplicate category rejected with 409
        mockMvc.perform(post("/api/admin/categories")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(catReq)))
                .andExpect(status().isConflict());

        // --- 2. Admin creates Quiz ---
        QuizCreateRequest quizReq = QuizCreateRequest.builder()
                .title("Java Fundamentals")
                .description("Basic Java concepts")
                .categoryId(categoryId)
                .difficulty(Difficulty.EASY)
                .duration(20)
                .passingPercentage(50.0)
                .maxAttempts(2)
                .build();

        MvcResult quizResult = mockMvc.perform(post("/api/admin/quizzes")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(quizReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("DRAFT"))
                .andReturn();

        JsonNode quizNode = objectMapper.readTree(quizResult.getResponse().getContentAsString());
        Long quizId = quizNode.path("data").path("id").asLong();

        // --- 3. Try publishing quiz with 0 questions (Should FAIL with 400) ---
        mockMvc.perform(patch("/api/admin/quizzes/" + quizId + "/publish")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("zero questions")));

        // --- 4. Admin adds Question 1 (10 marks) & Question 2 (20 marks) ---
        OptionRequest q1Opt1 = OptionRequest.builder().optionText("JVM").isCorrect(true).build();
        OptionRequest q1Opt2 = OptionRequest.builder().optionText("V8").isCorrect(false).build();
        QuestionCreateRequest q1Req = QuestionCreateRequest.builder()
                .questionText("What executes Java bytecode?")
                .marks(10)
                .difficulty(Difficulty.EASY)
                .options(List.of(q1Opt1, q1Opt2))
                .build();

        MvcResult q1Result = mockMvc.perform(post("/api/admin/quizzes/" + quizId + "/questions")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(q1Req)))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode q1Node = objectMapper.readTree(q1Result.getResponse().getContentAsString());
        Long q1Id = q1Node.path("data").path("id").asLong();
        Long q1CorrectOptId = q1Node.path("data").path("options").get(0).path("id").asLong();

        OptionRequest q2Opt1 = OptionRequest.builder().optionText("true").isCorrect(true).build();
        OptionRequest q2Opt2 = OptionRequest.builder().optionText("false").isCorrect(false).build();
        QuestionCreateRequest q2Req = QuestionCreateRequest.builder()
                .questionText("Is Java object-oriented?")
                .marks(20)
                .difficulty(Difficulty.MEDIUM)
                .options(List.of(q2Opt1, q2Opt2))
                .build();

        MvcResult q2Result = mockMvc.perform(post("/api/admin/quizzes/" + quizId + "/questions")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(q2Req)))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode q2Node = objectMapper.readTree(q2Result.getResponse().getContentAsString());
        Long q2Id = q2Node.path("data").path("id").asLong();
        Long q2WrongOptId = q2Node.path("data").path("options").get(1).path("id").asLong();

        // --- 5. Publish Quiz (Now succeeds) ---
        mockMvc.perform(patch("/api/admin/quizzes/" + quizId + "/publish")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PUBLISHED"));

        // --- 6. Student A discovers Quiz ---
        mockMvc.perform(get("/api/student/quizzes/" + quizId)
                        .header("Authorization", "Bearer " + studentAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("Java Fundamentals"))
                .andExpect(jsonPath("$.data.questions", hasSize(2)))
                // Verify answers are strictly masked
                .andExpect(jsonPath("$.data.questions[0].options[0].isCorrect").doesNotExist())
                .andExpect(jsonPath("$.data.questions[0].explanation").doesNotExist());

        // --- 7. Student A starts Attempt 1 ---
        QuizStartRequest startReq = QuizStartRequest.builder().quizId(quizId).build();
        MvcResult attempt1Result = mockMvc.perform(post("/api/student/attempts/start")
                        .header("Authorization", "Bearer " + studentAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(startReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.attemptNumber").value(1))
                .andExpect(jsonPath("$.data.questions", hasSize(2)))
                .andReturn();

        JsonNode attempt1Node = objectMapper.readTree(attempt1Result.getResponse().getContentAsString());
        Long attempt1Id = attempt1Node.path("data").path("attemptId").asLong();

        // Starting another concurrent active attempt is blocked
        mockMvc.perform(post("/api/student/attempts/start")
                        .header("Authorization", "Bearer " + studentAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(startReq)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("already have an active in-progress attempt")));

        // --- 8. Student A submits answers (Q1: correct [10 marks], Q2: wrong [0/20 marks]) ---
        QuizSubmitRequest submitReq = QuizSubmitRequest.builder()
                .answers(List.of(
                        QuestionAnswerRequest.builder().questionId(q1Id).selectedOptionId(q1CorrectOptId).build(),
                        QuestionAnswerRequest.builder().questionId(q2Id).selectedOptionId(q2WrongOptId).build()
                ))
                .build();

        mockMvc.perform(post("/api/student/attempts/" + attempt1Id + "/submit")
                        .header("Authorization", "Bearer " + studentAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(submitReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.score").value(10))
                .andExpect(jsonPath("$.data.totalMarks").value(30))
                .andExpect(jsonPath("$.data.percentage").value(33.33))
                .andExpect(jsonPath("$.data.passed").value(false)) // 33.33% < 50.0%
                .andExpect(jsonPath("$.data.status").value("COMPLETED"));

        // --- 9. Student A reviews Result & Detailed Review ---
        mockMvc.perform(get("/api/student/results/" + attempt1Id)
                        .header("Authorization", "Bearer " + studentAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.obtainedMarks").value(10))
                .andExpect(jsonPath("$.data.passed").value(false));

        mockMvc.perform(get("/api/student/results/" + attempt1Id + "/review")
                        .header("Authorization", "Bearer " + studentAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.questions", hasSize(2)))
                .andExpect(jsonPath("$.data.questions[0].isCorrect").value(true))
                .andExpect(jsonPath("$.data.questions[1].isCorrect").value(false));

        // --- 10. Security: Student B cannot access Student A's result ---
        mockMvc.perform(get("/api/student/results/" + attempt1Id)
                        .header("Authorization", "Bearer " + studentBToken))
                .andExpect(status().isNotFound());

        // --- 11. Security: Student cannot access Admin endpoints ---
        mockMvc.perform(get("/api/admin/users")
                        .header("Authorization", "Bearer " + studentAToken))
                .andExpect(status().isForbidden());

        // --- 12. Security: Unauthenticated access returns 401 ---
        mockMvc.perform(get("/api/student/dashboard"))
                .andExpect(status().isUnauthorized());
    }
}
