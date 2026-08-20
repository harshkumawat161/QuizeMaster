package com.dailycodework.QuizeMaster.service;

import com.dailycodework.QuizeMaster.dto.PageResponse;
import com.dailycodework.QuizeMaster.dto.QuizCreateRequest;
import com.dailycodework.QuizeMaster.dto.QuizResponse;
import com.dailycodework.QuizeMaster.dto.QuizUpdateRequest;
import com.dailycodework.QuizeMaster.entity.Category;
import com.dailycodework.QuizeMaster.entity.Difficulty;
import com.dailycodework.QuizeMaster.entity.Quiz;
import com.dailycodework.QuizeMaster.entity.QuizStatus;
import com.dailycodework.QuizeMaster.exception.BadRequestException;
import com.dailycodework.QuizeMaster.exception.ResourceNotFoundException;
import com.dailycodework.QuizeMaster.repository.CategoryRepository;
import com.dailycodework.QuizeMaster.repository.QuestionRepository;
import com.dailycodework.QuizeMaster.repository.QuizRepository;
import com.dailycodework.QuizeMaster.service.impl.QuizServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuizServiceTest {

    @Mock
    private QuizRepository quizRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private QuestionRepository questionRepository;

    @InjectMocks
    private QuizServiceImpl quizService;

    @Test
    @DisplayName("Create Quiz - Success")
    void testCreateQuiz_Success() {
        Category category = Category.builder().id(1L).name("Java").build();

        QuizCreateRequest request = QuizCreateRequest.builder()
                .title("Java Basics")
                .description("Introductory Java")
                .categoryId(1L)
                .difficulty(Difficulty.EASY)
                .duration(30)
                .passingPercentage(70.0)
                .maxAttempts(3)
                .build();

        Quiz savedQuiz = Quiz.builder()
                .id(10L)
                .title("Java Basics")
                .description("Introductory Java")
                .category(category)
                .difficulty(Difficulty.EASY)
                .duration(30)
                .passingPercentage(70.0)
                .maxAttempts(3)
                .status(QuizStatus.DRAFT)
                .questions(new ArrayList<>())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(quizRepository.save(any(Quiz.class))).thenReturn(savedQuiz);

        QuizResponse response = quizService.createQuiz(request);

        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals("Java Basics", response.getTitle());
        assertEquals(QuizStatus.DRAFT, response.getStatus());
        verify(quizRepository, times(1)).save(any(Quiz.class));
    }

    @Test
    @DisplayName("Create Quiz - Category Not Found Throws ResourceNotFoundException")
    void testCreateQuiz_CategoryNotFound() {
        QuizCreateRequest request = QuizCreateRequest.builder()
                .title("Java Basics")
                .categoryId(999L)
                .difficulty(Difficulty.EASY)
                .duration(30)
                .passingPercentage(70.0)
                .maxAttempts(3)
                .build();

        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> quizService.createQuiz(request));
        verify(quizRepository, never()).save(any());
    }

    @Test
    @DisplayName("Get Quiz By ID - Success")
    void testGetQuizById_Success() {
        Quiz quiz = Quiz.builder()
                .id(1L)
                .title("Spring Core")
                .status(QuizStatus.DRAFT)
                .questions(new ArrayList<>())
                .build();

        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));

        QuizResponse response = quizService.getQuizById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Spring Core", response.getTitle());
    }

    @Test
    @DisplayName("Get Quiz By ID - Not Found")
    void testGetQuizById_NotFound() {
        when(quizRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> quizService.getQuizById(999L));
    }

    @Test
    @DisplayName("Update Quiz - Success")
    void testUpdateQuiz_Success() {
        Category category = Category.builder().id(1L).name("Java").build();
        Quiz existingQuiz = Quiz.builder()
                .id(1L)
                .title("Old Title")
                .category(category)
                .difficulty(Difficulty.EASY)
                .duration(20)
                .passingPercentage(50.0)
                .maxAttempts(1)
                .status(QuizStatus.DRAFT)
                .questions(new ArrayList<>())
                .build();

        QuizUpdateRequest updateRequest = QuizUpdateRequest.builder()
                .title("New Title")
                .description("New Description")
                .categoryId(1L)
                .difficulty(Difficulty.MEDIUM)
                .duration(45)
                .passingPercentage(75.0)
                .maxAttempts(2)
                .build();

        when(quizRepository.findById(1L)).thenReturn(Optional.of(existingQuiz));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(quizRepository.save(any(Quiz.class))).thenReturn(existingQuiz);

        QuizResponse response = quizService.updateQuiz(1L, updateRequest);

        assertNotNull(response);
        assertEquals("New Title", existingQuiz.getTitle());
        assertEquals(Difficulty.MEDIUM, existingQuiz.getDifficulty());
    }

    @Test
    @DisplayName("Delete Quiz - Success")
    void testDeleteQuiz_Success() {
        Quiz quiz = Quiz.builder().id(1L).title("To Delete").build();

        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));
        doNothing().when(quizRepository).delete(quiz);

        quizService.deleteQuiz(1L);

        verify(quizRepository, times(1)).delete(quiz);
    }

    @Test
    @DisplayName("Publish Quiz - Throws BadRequestException when Zero Questions")
    void testPublishQuiz_ZeroQuestions() {
        Quiz quiz = Quiz.builder().id(1L).title("Empty Quiz").status(QuizStatus.DRAFT).build();

        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));
        when(questionRepository.countByQuizId(1L)).thenReturn(0L);

        BadRequestException ex = assertThrows(BadRequestException.class, () -> quizService.publishQuiz(1L));
        assertTrue(ex.getMessage().contains("zero questions"));
        verify(quizRepository, never()).save(quiz);
    }

    @Test
    @DisplayName("Publish Quiz - Success with at least One Question")
    void testPublishQuiz_SuccessWithQuestions() {
        Quiz quiz = Quiz.builder()
                .id(1L)
                .title("Complete Quiz")
                .status(QuizStatus.DRAFT)
                .questions(new ArrayList<>())
                .build();

        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));
        when(questionRepository.countByQuizId(1L)).thenReturn(5L);
        when(quizRepository.save(any(Quiz.class))).thenReturn(quiz);

        QuizResponse response = quizService.publishQuiz(1L);

        assertNotNull(response);
        assertEquals(QuizStatus.PUBLISHED, quiz.getStatus());
        verify(quizRepository, times(1)).save(quiz);
    }

    @Test
    @DisplayName("Unpublish Quiz - Success")
    void testUnpublishQuiz_Success() {
        Quiz quiz = Quiz.builder()
                .id(1L)
                .title("Published Quiz")
                .status(QuizStatus.PUBLISHED)
                .questions(new ArrayList<>())
                .build();

        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));
        when(quizRepository.save(any(Quiz.class))).thenReturn(quiz);

        QuizResponse response = quizService.unpublishQuiz(1L);

        assertNotNull(response);
        assertEquals(QuizStatus.UNPUBLISHED, quiz.getStatus());
        verify(quizRepository, times(1)).save(quiz);
    }

    @Test
    @DisplayName("Get All Quizzes with Dynamic Filter and Pagination")
    void testGetAllQuizzes_Filtering() {
        Quiz quiz = Quiz.builder().id(1L).title("Advanced Java").status(QuizStatus.PUBLISHED).build();
        Page<Quiz> page = new PageImpl<>(List.of(quiz));

        when(quizRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        PageResponse<QuizResponse> result = quizService.getAllQuizzes(
                0, 10, "id", "asc", 1L, Difficulty.HARD, QuizStatus.PUBLISHED, "Java");

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Advanced Java", result.getContent().get(0).getTitle());
    }
}
