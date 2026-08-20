package com.dailycodework.QuizeMaster.controller;

import com.dailycodework.QuizeMaster.dto.OptionRequest;
import com.dailycodework.QuizeMaster.dto.OptionResponse;
import com.dailycodework.QuizeMaster.dto.QuestionCreateRequest;
import com.dailycodework.QuizeMaster.dto.QuestionResponse;
import com.dailycodework.QuizeMaster.dto.QuestionUpdateRequest;
import com.dailycodework.QuizeMaster.entity.Difficulty;
import com.dailycodework.QuizeMaster.entity.QuestionType;
import com.dailycodework.QuizeMaster.exception.BadRequestException;
import com.dailycodework.QuizeMaster.exception.GlobalExceptionHandler;
import com.dailycodework.QuizeMaster.exception.ResourceNotFoundException;
import com.dailycodework.QuizeMaster.service.QuestionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class QuestionControllerTest {

    private MockMvc mockMvc;

    @Mock
    private QuestionService questionService;

    @InjectMocks
    private QuestionController questionController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(questionController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("POST /api/admin/quizzes/{quizId}/questions - Successful Add Question (201 Created)")
    void testAddQuestionToQuiz_Success() throws Exception {
        OptionRequest opt1 = OptionRequest.builder().optionText("Java").isCorrect(true).build();
        OptionRequest opt2 = OptionRequest.builder().optionText("Python").isCorrect(false).build();

        QuestionCreateRequest request = QuestionCreateRequest.builder()
                .questionText("Which language runs on JVM?")
                .marks(2)
                .explanation("Java compiles to bytecode.")
                .difficulty(Difficulty.EASY)
                .options(List.of(opt1, opt2))
                .build();

        OptionResponse resOpt1 = OptionResponse.builder().id(1L).optionText("Java").isCorrect(true).build();
        OptionResponse resOpt2 = OptionResponse.builder().id(2L).optionText("Python").isCorrect(false).build();

        QuestionResponse response = QuestionResponse.builder()
                .id(10L)
                .quizId(1L)
                .quizTitle("Java Basics")
                .questionText("Which language runs on JVM?")
                .marks(2)
                .difficulty(Difficulty.EASY)
                .questionType(QuestionType.MULTIPLE_CHOICE)
                .options(List.of(resOpt1, resOpt2))
                .createdAt(LocalDateTime.now())
                .build();

        when(questionService.addQuestionToQuiz(eq(1L), any(QuestionCreateRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/admin/quizzes/{quizId}/questions", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Question added to quiz successfully"))
                .andExpect(jsonPath("$.data.id").value(10))
                .andExpect(jsonPath("$.data.questionText").value("Which language runs on JVM?"))
                .andExpect(jsonPath("$.data.options", hasSize(2)));

        verify(questionService, times(1)).addQuestionToQuiz(eq(1L), any(QuestionCreateRequest.class));
    }

    @Test
    @DisplayName("POST /api/admin/quizzes/{quizId}/questions - Validation Error with Blank Text or Missing Options")
    void testAddQuestionToQuiz_ValidationError() throws Exception {
        QuestionCreateRequest invalidRequest = QuestionCreateRequest.builder()
                .questionText("") // Blank
                .marks(0) // Must be >= 1
                .options(List.of()) // Empty options
                .build();

        mockMvc.perform(post("/api/admin/quizzes/{quizId}/questions", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.questionText").exists())
                .andExpect(jsonPath("$.validationErrors.marks").exists())
                .andExpect(jsonPath("$.validationErrors.options").exists());
    }

    @Test
    @DisplayName("POST /api/admin/quizzes/{quizId}/questions - Quiz Not Found (404 Not Found)")
    void testAddQuestionToQuiz_QuizNotFound() throws Exception {
        OptionRequest opt1 = OptionRequest.builder().optionText("A").isCorrect(true).build();
        OptionRequest opt2 = OptionRequest.builder().optionText("B").isCorrect(false).build();

        QuestionCreateRequest request = QuestionCreateRequest.builder()
                .questionText("Sample Question?")
                .marks(1)
                .difficulty(Difficulty.EASY)
                .options(List.of(opt1, opt2))
                .build();

        when(questionService.addQuestionToQuiz(eq(999L), any(QuestionCreateRequest.class)))
                .thenThrow(new ResourceNotFoundException("Quiz", "id", 999L));

        mockMvc.perform(post("/api/admin/quizzes/{quizId}/questions", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("GET /api/admin/quizzes/{quizId}/questions - View Questions for Quiz (200 OK)")
    void testGetQuestionsByQuizId() throws Exception {
        QuestionResponse q1 = QuestionResponse.builder().id(1L).questionText("Question 1").build();
        QuestionResponse q2 = QuestionResponse.builder().id(2L).questionText("Question 2").build();

        when(questionService.getQuestionsByQuizId(1L)).thenReturn(List.of(q1, q2));

        mockMvc.perform(get("/api/admin/quizzes/{quizId}/questions", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].questionText").value("Question 1"));

        verify(questionService, times(1)).getQuestionsByQuizId(1L);
    }

    @Test
    @DisplayName("GET /api/admin/questions/{id} - Get Question by ID (200 OK)")
    void testGetQuestionById_Success() throws Exception {
        QuestionResponse q = QuestionResponse.builder().id(5L).questionText("Sample Question").build();

        when(questionService.getQuestionById(5L)).thenReturn(q);

        mockMvc.perform(get("/api/admin/questions/{id}", 5L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(5))
                .andExpect(jsonPath("$.data.questionText").value("Sample Question"));
    }

    @Test
    @DisplayName("PUT /api/admin/questions/{id} - Update Question (200 OK)")
    void testUpdateQuestion_Success() throws Exception {
        OptionRequest opt1 = OptionRequest.builder().optionText("Option 1").isCorrect(true).build();
        OptionRequest opt2 = OptionRequest.builder().optionText("Option 2").isCorrect(false).build();

        QuestionUpdateRequest request = QuestionUpdateRequest.builder()
                .questionText("Updated Question?")
                .marks(3)
                .difficulty(Difficulty.HARD)
                .options(List.of(opt1, opt2))
                .build();

        QuestionResponse updatedResponse = QuestionResponse.builder()
                .id(1L)
                .questionText("Updated Question?")
                .marks(3)
                .difficulty(Difficulty.HARD)
                .build();

        when(questionService.updateQuestion(eq(1L), any(QuestionUpdateRequest.class))).thenReturn(updatedResponse);

        mockMvc.perform(put("/api/admin/questions/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.questionText").value("Updated Question?"))
                .andExpect(jsonPath("$.data.marks").value(3));

        verify(questionService, times(1)).updateQuestion(eq(1L), any(QuestionUpdateRequest.class));
    }

    @Test
    @DisplayName("DELETE /api/admin/questions/{id} - Delete Question (200 OK)")
    void testDeleteQuestion_Success() throws Exception {
        doNothing().when(questionService).deleteQuestion(1L);

        mockMvc.perform(delete("/api/admin/questions/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Question deleted successfully"));

        verify(questionService, times(1)).deleteQuestion(1L);
    }
}
