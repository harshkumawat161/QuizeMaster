package com.dailycodework.QuizeMaster.service;

import com.dailycodework.QuizeMaster.dto.PageResponse;
import com.dailycodework.QuizeMaster.dto.StudentQuizDetailResponse;
import com.dailycodework.QuizeMaster.dto.StudentQuizSummaryResponse;
import com.dailycodework.QuizeMaster.entity.Category;
import com.dailycodework.QuizeMaster.entity.Difficulty;
import com.dailycodework.QuizeMaster.entity.Option;
import com.dailycodework.QuizeMaster.entity.Question;
import com.dailycodework.QuizeMaster.entity.QuestionType;
import com.dailycodework.QuizeMaster.entity.Quiz;
import com.dailycodework.QuizeMaster.entity.QuizStatus;
import com.dailycodework.QuizeMaster.entity.Role;
import com.dailycodework.QuizeMaster.entity.User;
import com.dailycodework.QuizeMaster.entity.UserStatus;
import com.dailycodework.QuizeMaster.exception.ResourceNotFoundException;
import com.dailycodework.QuizeMaster.repository.QuestionRepository;
import com.dailycodework.QuizeMaster.repository.QuizAttemptRepository;
import com.dailycodework.QuizeMaster.repository.QuizRepository;
import com.dailycodework.QuizeMaster.repository.UserRepository;
import com.dailycodework.QuizeMaster.service.impl.StudentQuizServiceImpl;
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

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentQuizServiceTest {

    @Mock
    private QuizRepository quizRepository;

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private QuizAttemptRepository quizAttemptRepository;

    @InjectMocks
    private StudentQuizServiceImpl studentQuizService;

    @Test
    @DisplayName("Get Published Quizzes - Calculates Remaining Attempts and Summarizes Quiz")
    void testGetPublishedQuizzes_Success() {
        User student = User.builder().id(10L).email("student@quizmaster.com").role(Role.STUDENT).build();
        Category category = Category.builder().id(1L).name("Java").build();

        Quiz quiz = Quiz.builder()
                .id(100L)
                .title("Java Core Basics")
                .description("Introductory Java quiz")
                .category(category)
                .difficulty(Difficulty.EASY)
                .duration(25)
                .passingPercentage(60.0)
                .maxAttempts(3)
                .status(QuizStatus.PUBLISHED)
                .questions(List.of(Question.builder().id(1L).marks(5).build()))
                .build();

        Page<Quiz> quizPage = new PageImpl<>(List.of(quiz));

        when(userRepository.findByEmailIgnoreCase("student@quizmaster.com")).thenReturn(Optional.of(student));
        when(quizRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(quizPage);
        when(quizAttemptRepository.countByUserIdAndQuizId(10L, 100L)).thenReturn(1L);

        PageResponse<StudentQuizSummaryResponse> response = studentQuizService.getPublishedQuizzes(
                "student@quizmaster.com", 0, 10, "createdAt", "desc", 1L, Difficulty.EASY, 30, "Java");

        assertNotNull(response);
        assertEquals(1, response.getContent().size());
        StudentQuizSummaryResponse summary = response.getContent().get(0);
        assertEquals("Java Core Basics", summary.getTitle());
        assertEquals("Java", summary.getCategoryName());
        assertEquals(2, summary.getRemainingAttempts()); // 3 max - 1 used = 2 remaining
        assertEquals(1, summary.getTotalQuestions());
        assertEquals(5, summary.getTotalMarks());
    }

    @Test
    @DisplayName("Get Published Quiz By ID - Success and Sanitizes Questions/Options")
    void testGetPublishedQuizById_Success() {
        User student = User.builder().id(10L).email("student@quizmaster.com").build();
        Category category = Category.builder().id(1L).name("Spring").build();

        Option opt1 = Option.builder().id(1L).optionText("IOC Container").isCorrect(true).build();
        Option opt2 = Option.builder().id(2L).optionText("Browser Engine").isCorrect(false).build();

        Question q1 = Question.builder()
                .id(1L)
                .questionText("What does Spring manage?")
                .marks(4)
                .explanation("Secret explanation that should not leak")
                .difficulty(Difficulty.MEDIUM)
                .questionType(QuestionType.MULTIPLE_CHOICE)
                .options(List.of(opt1, opt2))
                .build();

        Quiz quiz = Quiz.builder()
                .id(200L)
                .title("Spring Core")
                .category(category)
                .difficulty(Difficulty.MEDIUM)
                .duration(30)
                .passingPercentage(70.0)
                .maxAttempts(2)
                .status(QuizStatus.PUBLISHED)
                .questions(List.of(q1))
                .build();

        when(userRepository.findByEmailIgnoreCase("student@quizmaster.com")).thenReturn(Optional.of(student));
        when(quizRepository.findById(200L)).thenReturn(Optional.of(quiz));
        when(questionRepository.findByQuizId(200L)).thenReturn(List.of(q1));
        when(quizAttemptRepository.countByUserIdAndQuizId(10L, 200L)).thenReturn(0L);

        StudentQuizDetailResponse detail = studentQuizService.getPublishedQuizById("student@quizmaster.com", 200L);

        assertNotNull(detail);
        assertEquals("Spring Core", detail.getTitle());
        assertEquals(2, detail.getRemainingAttempts());
        assertEquals(1, detail.getQuestions().size());

        // Verify sanitized fields
        assertEquals("What does Spring manage?", detail.getQuestions().get(0).getQuestionText());
        assertEquals(2, detail.getQuestions().get(0).getOptions().size());
        assertEquals("IOC Container", detail.getQuestions().get(0).getOptions().get(0).getOptionText());
    }

    @Test
    @DisplayName("Get Published Quiz By ID - Throws ResourceNotFoundException for DRAFT or UNPUBLISHED Quizzes")
    void testGetPublishedQuizById_DraftStatus_ThrowsNotFound() {
        User student = User.builder().id(10L).email("student@quizmaster.com").build();
        Quiz draftQuiz = Quiz.builder().id(300L).title("Draft Quiz").status(QuizStatus.DRAFT).build();

        when(userRepository.findByEmailIgnoreCase("student@quizmaster.com")).thenReturn(Optional.of(student));
        when(quizRepository.findById(300L)).thenReturn(Optional.of(draftQuiz));

        assertThrows(ResourceNotFoundException.class,
                () -> studentQuizService.getPublishedQuizById("student@quizmaster.com", 300L));
    }
}
