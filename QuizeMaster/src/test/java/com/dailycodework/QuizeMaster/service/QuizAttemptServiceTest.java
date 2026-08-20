package com.dailycodework.QuizeMaster.service;

import com.dailycodework.QuizeMaster.dto.AttemptDetailResponse;
import com.dailycodework.QuizeMaster.dto.QuestionAnswerRequest;
import com.dailycodework.QuizeMaster.dto.QuizResultResponse;
import com.dailycodework.QuizeMaster.dto.QuizStartRequest;
import com.dailycodework.QuizeMaster.dto.QuizStartResponse;
import com.dailycodework.QuizeMaster.dto.QuizSubmitRequest;
import com.dailycodework.QuizeMaster.dto.StudentAttemptSummaryResponse;
import com.dailycodework.QuizeMaster.entity.AttemptStatus;
import com.dailycodework.QuizeMaster.entity.Category;
import com.dailycodework.QuizeMaster.entity.Difficulty;
import com.dailycodework.QuizeMaster.entity.Option;
import com.dailycodework.QuizeMaster.entity.Question;
import com.dailycodework.QuizeMaster.entity.Quiz;
import com.dailycodework.QuizeMaster.entity.QuizAttempt;
import com.dailycodework.QuizeMaster.entity.QuizStatus;
import com.dailycodework.QuizeMaster.entity.Role;
import com.dailycodework.QuizeMaster.entity.User;
import com.dailycodework.QuizeMaster.exception.BadRequestException;
import com.dailycodework.QuizeMaster.exception.ResourceNotFoundException;
import com.dailycodework.QuizeMaster.repository.QuizAttemptRepository;
import com.dailycodework.QuizeMaster.repository.QuizRepository;
import com.dailycodework.QuizeMaster.repository.UserRepository;
import com.dailycodework.QuizeMaster.service.impl.QuizAttemptServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuizAttemptServiceTest {

    @Mock
    private QuizRepository quizRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private QuizAttemptRepository quizAttemptRepository;

    @InjectMocks
    private QuizAttemptServiceImpl quizAttemptService;

    @Test
    @DisplayName("Start Quiz - Success with Authoritative Server Time and Sanitized Questions")
    void testStartQuiz_Success() {
        User student = User.builder().id(10L).email("student@quizmaster.com").role(Role.STUDENT).build();
        Category category = Category.builder().id(1L).name("Java").build();

        Option opt1 = Option.builder().id(1L).optionText("Java").isCorrect(true).build();
        Option opt2 = Option.builder().id(2L).optionText("C").isCorrect(false).build();

        Question q1 = Question.builder().id(1L).questionText("Question 1").marks(5).options(List.of(opt1, opt2)).build();

        Quiz quiz = Quiz.builder()
                .id(100L)
                .title("Java Assessment")
                .category(category)
                .duration(20)
                .maxAttempts(3)
                .status(QuizStatus.PUBLISHED)
                .questions(List.of(q1))
                .build();

        QuizAttempt savedAttempt = QuizAttempt.builder()
                .id(500L)
                .user(student)
                .quiz(quiz)
                .attemptNumber(1)
                .status(AttemptStatus.IN_PROGRESS)
                .startedAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusMinutes(20))
                .totalMarks(5)
                .build();

        when(userRepository.findByEmailIgnoreCase("student@quizmaster.com")).thenReturn(Optional.of(student));
        when(quizRepository.findById(100L)).thenReturn(Optional.of(quiz));
        when(quizAttemptRepository.findFirstByUserIdAndQuizIdAndStatus(10L, 100L, AttemptStatus.IN_PROGRESS))
                .thenReturn(Optional.empty());
        when(quizAttemptRepository.countByUserIdAndQuizId(10L, 100L)).thenReturn(0L);
        when(quizAttemptRepository.save(any(QuizAttempt.class))).thenReturn(savedAttempt);

        QuizStartRequest request = QuizStartRequest.builder().quizId(100L).build();
        QuizStartResponse response = quizAttemptService.startQuiz("student@quizmaster.com", request);

        assertNotNull(response);
        assertEquals(500L, response.getAttemptId());
        assertEquals(1, response.getAttemptNumber());
        assertEquals(20, response.getDurationMinutes());
        assertEquals(1, response.getQuestions().size());
        assertEquals("Question 1", response.getQuestions().get(0).getQuestionText());
        verify(quizAttemptRepository, times(1)).save(any(QuizAttempt.class));
    }

    @Test
    @DisplayName("Start Quiz - Fails when Quiz is not PUBLISHED")
    void testStartQuiz_NotPublished() {
        User student = User.builder().id(10L).email("student@quizmaster.com").build();
        Quiz draftQuiz = Quiz.builder().id(100L).status(QuizStatus.DRAFT).build();

        when(userRepository.findByEmailIgnoreCase("student@quizmaster.com")).thenReturn(Optional.of(student));
        when(quizRepository.findById(100L)).thenReturn(Optional.of(draftQuiz));

        QuizStartRequest request = QuizStartRequest.builder().quizId(100L).build();

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> quizAttemptService.startQuiz("student@quizmaster.com", request));

        assertTrue(ex.getMessage().contains("not published"));
        verify(quizAttemptRepository, never()).save(any());
    }

    @Test
    @DisplayName("Start Quiz - Fails when Max Attempts Exceeded")
    void testStartQuiz_MaxAttemptsExceeded() {
        User student = User.builder().id(10L).email("student@quizmaster.com").build();
        Quiz quiz = Quiz.builder().id(100L).maxAttempts(2).status(QuizStatus.PUBLISHED).build();

        when(userRepository.findByEmailIgnoreCase("student@quizmaster.com")).thenReturn(Optional.of(student));
        when(quizRepository.findById(100L)).thenReturn(Optional.of(quiz));
        when(quizAttemptRepository.findFirstByUserIdAndQuizIdAndStatus(10L, 100L, AttemptStatus.IN_PROGRESS))
                .thenReturn(Optional.empty());
        when(quizAttemptRepository.countByUserIdAndQuizId(10L, 100L)).thenReturn(2L);

        QuizStartRequest request = QuizStartRequest.builder().quizId(100L).build();

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> quizAttemptService.startQuiz("student@quizmaster.com", request));

        assertTrue(ex.getMessage().contains("maximum allowed attempts"));
    }

    @Test
    @DisplayName("Start Quiz - Fails when Active In-Progress Attempt Exists")
    void testStartQuiz_ActiveAttemptExists() {
        User student = User.builder().id(10L).email("student@quizmaster.com").build();
        Quiz quiz = Quiz.builder().id(100L).duration(30).status(QuizStatus.PUBLISHED).build();

        QuizAttempt activeAttempt = QuizAttempt.builder()
                .id(1L)
                .attemptNumber(1)
                .status(AttemptStatus.IN_PROGRESS)
                .expiresAt(LocalDateTime.now().plusMinutes(15))
                .build();

        when(userRepository.findByEmailIgnoreCase("student@quizmaster.com")).thenReturn(Optional.of(student));
        when(quizRepository.findById(100L)).thenReturn(Optional.of(quiz));
        when(quizAttemptRepository.findFirstByUserIdAndQuizIdAndStatus(10L, 100L, AttemptStatus.IN_PROGRESS))
                .thenReturn(Optional.of(activeAttempt));

        QuizStartRequest request = QuizStartRequest.builder().quizId(100L).build();

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> quizAttemptService.startQuiz("student@quizmaster.com", request));

        assertTrue(ex.getMessage().contains("already have an active in-progress attempt"));
    }

    @Test
    @DisplayName("Get Attempt By ID - Auto expires when overdue")
    void testGetAttemptById_AutoExpires() {
        User student = User.builder().id(10L).email("student@quizmaster.com").build();
        Quiz quiz = Quiz.builder().id(100L).title("Java Quiz").build();

        QuizAttempt overdueAttempt = QuizAttempt.builder()
                .id(50L)
                .user(student)
                .quiz(quiz)
                .attemptNumber(1)
                .status(AttemptStatus.IN_PROGRESS)
                .startedAt(LocalDateTime.now().minusMinutes(40))
                .expiresAt(LocalDateTime.now().minusMinutes(10)) // Expired 10 min ago
                .build();

        when(userRepository.findByEmailIgnoreCase("student@quizmaster.com")).thenReturn(Optional.of(student));
        when(quizAttemptRepository.findByIdAndUserId(50L, 10L)).thenReturn(Optional.of(overdueAttempt));
        when(quizAttemptRepository.save(any(QuizAttempt.class))).thenReturn(overdueAttempt);

        AttemptDetailResponse response = quizAttemptService.getAttemptById("student@quizmaster.com", 50L);

        assertNotNull(response);
        assertEquals(AttemptStatus.TIME_EXPIRED, overdueAttempt.getStatus());
        verify(quizAttemptRepository, times(1)).save(overdueAttempt);
    }

    @Test
    @DisplayName("Get Student Attempts - Success")
    void testGetStudentAttempts_Success() {
        User student = User.builder().id(10L).email("student@quizmaster.com").build();
        Quiz quiz = Quiz.builder().id(100L).title("Java Quiz").build();

        QuizAttempt attempt = QuizAttempt.builder()
                .id(1L)
                .quiz(quiz)
                .attemptNumber(1)
                .status(AttemptStatus.COMPLETED)
                .score(10)
                .totalMarks(10)
                .percentage(100.0)
                .passed(true)
                .build();

        when(userRepository.findByEmailIgnoreCase("student@quizmaster.com")).thenReturn(Optional.of(student));
        when(quizAttemptRepository.findByUserIdOrderByStartedAtDesc(10L)).thenReturn(List.of(attempt));

        List<StudentAttemptSummaryResponse> attempts = quizAttemptService.getStudentAttempts("student@quizmaster.com");

        assertEquals(1, attempts.size());
        assertEquals("Java Quiz", attempts.get(0).getQuizTitle());
        assertEquals(100.0, attempts.get(0).getPercentage());
    }

    @Test
    @DisplayName("Submit Quiz - All Answers Correct (100% Score, Passed)")
    void testSubmitQuiz_AllCorrect_Passed() {
        User student = User.builder().id(10L).email("student@quizmaster.com").build();

        Option opt1 = Option.builder().id(101L).optionText("Correct A").isCorrect(true).build();
        Option opt2 = Option.builder().id(102L).optionText("Wrong B").isCorrect(false).build();
        Question q1 = Question.builder().id(1L).questionText("Q1").marks(10).options(List.of(opt1, opt2)).build();

        Quiz quiz = Quiz.builder()
                .id(50L)
                .title("Java Test")
                .passingPercentage(70.0)
                .questions(List.of(q1))
                .build();

        QuizAttempt attempt = QuizAttempt.builder()
                .id(200L)
                .user(student)
                .quiz(quiz)
                .attemptNumber(1)
                .status(AttemptStatus.IN_PROGRESS)
                .startedAt(LocalDateTime.now().minusMinutes(5))
                .expiresAt(LocalDateTime.now().plusMinutes(25))
                .answers(new ArrayList<>())
                .build();

        when(userRepository.findByEmailIgnoreCase("student@quizmaster.com")).thenReturn(Optional.of(student));
        when(quizAttemptRepository.findByIdAndUserId(200L, 10L)).thenReturn(Optional.of(attempt));
        when(quizAttemptRepository.save(any(QuizAttempt.class))).thenAnswer(invocation -> invocation.getArgument(0));

        QuizSubmitRequest request = QuizSubmitRequest.builder()
                .answers(List.of(QuestionAnswerRequest.builder().questionId(1L).selectedOptionId(101L).build()))
                .build();

        QuizResultResponse result = quizAttemptService.submitQuiz("student@quizmaster.com", 200L, request);

        assertNotNull(result);
        assertEquals(AttemptStatus.COMPLETED, result.getStatus());
        assertEquals(10, result.getScore());
        assertEquals(10, result.getTotalMarks());
        assertEquals(100.0, result.getPercentage());
        assertTrue(result.getPassed());
        assertEquals(1, result.getCorrectAnswers());
        assertEquals(0, result.getIncorrectAnswers());
        assertEquals(0, result.getUnanswered());
    }

    @Test
    @DisplayName("Submit Quiz - Partial Correct and Failed (50% < 70% Passing Percentage)")
    void testSubmitQuiz_PartialCorrect_Failed() {
        User student = User.builder().id(10L).email("student@quizmaster.com").build();

        Option opt1 = Option.builder().id(1L).optionText("A").isCorrect(true).build();
        Option opt2 = Option.builder().id(2L).optionText("B").isCorrect(false).build();
        Question q1 = Question.builder().id(10L).marks(5).options(List.of(opt1, opt2)).build();

        Option opt3 = Option.builder().id(3L).optionText("C").isCorrect(true).build();
        Option opt4 = Option.builder().id(4L).optionText("D").isCorrect(false).build();
        Question q2 = Question.builder().id(20L).marks(5).options(List.of(opt3, opt4)).build();

        Quiz quiz = Quiz.builder()
                .id(50L)
                .title("Math Quiz")
                .passingPercentage(70.0)
                .questions(List.of(q1, q2))
                .build();

        QuizAttempt attempt = QuizAttempt.builder()
                .id(201L)
                .user(student)
                .quiz(quiz)
                .attemptNumber(1)
                .status(AttemptStatus.IN_PROGRESS)
                .startedAt(LocalDateTime.now().minusMinutes(5))
                .expiresAt(LocalDateTime.now().plusMinutes(25))
                .answers(new ArrayList<>())
                .build();

        when(userRepository.findByEmailIgnoreCase("student@quizmaster.com")).thenReturn(Optional.of(student));
        when(quizAttemptRepository.findByIdAndUserId(201L, 10L)).thenReturn(Optional.of(attempt));
        when(quizAttemptRepository.save(any(QuizAttempt.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // q1: correct (opt 1), q2: wrong (opt 4)
        QuizSubmitRequest request = QuizSubmitRequest.builder()
                .answers(List.of(
                        QuestionAnswerRequest.builder().questionId(10L).selectedOptionId(1L).build(),
                        QuestionAnswerRequest.builder().questionId(20L).selectedOptionId(4L).build()
                ))
                .build();

        QuizResultResponse result = quizAttemptService.submitQuiz("student@quizmaster.com", 201L, request);

        assertNotNull(result);
        assertEquals(5, result.getScore());
        assertEquals(10, result.getTotalMarks());
        assertEquals(50.0, result.getPercentage());
        assertFalse(result.getPassed()); // 50% < 70% threshold
        assertEquals(1, result.getCorrectAnswers());
        assertEquals(1, result.getIncorrectAnswers());
        assertEquals(0, result.getUnanswered());
    }

    @Test
    @DisplayName("Submit Quiz - Handles Unanswered Questions Correctly")
    void testSubmitQuiz_UnansweredQuestions() {
        User student = User.builder().id(10L).email("student@quizmaster.com").build();

        Option opt1 = Option.builder().id(1L).optionText("A").isCorrect(true).build();
        Question q1 = Question.builder().id(10L).marks(5).options(List.of(opt1)).build();
        Question q2 = Question.builder().id(20L).marks(5).options(List.of(opt1)).build();

        Quiz quiz = Quiz.builder()
                .id(50L)
                .passingPercentage(50.0)
                .questions(List.of(q1, q2))
                .build();

        QuizAttempt attempt = QuizAttempt.builder()
                .id(202L)
                .user(student)
                .quiz(quiz)
                .status(AttemptStatus.IN_PROGRESS)
                .startedAt(LocalDateTime.now().minusMinutes(2))
                .expiresAt(LocalDateTime.now().plusMinutes(10))
                .answers(new ArrayList<>())
                .build();

        when(userRepository.findByEmailIgnoreCase("student@quizmaster.com")).thenReturn(Optional.of(student));
        when(quizAttemptRepository.findByIdAndUserId(202L, 10L)).thenReturn(Optional.of(attempt));
        when(quizAttemptRepository.save(any(QuizAttempt.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Submit empty answers list
        QuizSubmitRequest request = QuizSubmitRequest.builder().answers(List.of()).build();

        QuizResultResponse result = quizAttemptService.submitQuiz("student@quizmaster.com", 202L, request);

        assertNotNull(result);
        assertEquals(0, result.getScore());
        assertEquals(10, result.getTotalMarks());
        assertEquals(0.0, result.getPercentage());
        assertFalse(result.getPassed());
        assertEquals(0, result.getCorrectAnswers());
        assertEquals(0, result.getIncorrectAnswers());
        assertEquals(2, result.getUnanswered());
    }

    @Test
    @DisplayName("Submit Quiz - Submitting after expiresAt marks status as TIME_EXPIRED")
    void testSubmitQuiz_TimeExpired() {
        User student = User.builder().id(10L).email("student@quizmaster.com").build();

        Option opt1 = Option.builder().id(1L).isCorrect(true).build();
        Question q1 = Question.builder().id(10L).marks(5).options(List.of(opt1)).build();

        Quiz quiz = Quiz.builder().id(50L).passingPercentage(50.0).questions(List.of(q1)).build();

        QuizAttempt attempt = QuizAttempt.builder()
                .id(203L)
                .user(student)
                .quiz(quiz)
                .status(AttemptStatus.IN_PROGRESS)
                .startedAt(LocalDateTime.now().minusMinutes(30))
                .expiresAt(LocalDateTime.now().minusMinutes(5)) // Expired 5 minutes ago
                .answers(new ArrayList<>())
                .build();

        when(userRepository.findByEmailIgnoreCase("student@quizmaster.com")).thenReturn(Optional.of(student));
        when(quizAttemptRepository.findByIdAndUserId(203L, 10L)).thenReturn(Optional.of(attempt));
        when(quizAttemptRepository.save(any(QuizAttempt.class))).thenAnswer(invocation -> invocation.getArgument(0));

        QuizSubmitRequest request = QuizSubmitRequest.builder()
                .answers(List.of(QuestionAnswerRequest.builder().questionId(10L).selectedOptionId(1L).build()))
                .build();

        QuizResultResponse result = quizAttemptService.submitQuiz("student@quizmaster.com", 203L, request);

        assertNotNull(result);
        assertEquals(AttemptStatus.TIME_EXPIRED, result.getStatus());
        assertEquals(5, result.getScore());
    }

    @Test
    @DisplayName("Submit Quiz - Attempt Already Completed Throws BadRequestException")
    void testSubmitQuiz_AlreadyCompleted() {
        User student = User.builder().id(10L).email("student@quizmaster.com").build();
        QuizAttempt attempt = QuizAttempt.builder().id(204L).status(AttemptStatus.COMPLETED).build();

        when(userRepository.findByEmailIgnoreCase("student@quizmaster.com")).thenReturn(Optional.of(student));
        when(quizAttemptRepository.findByIdAndUserId(204L, 10L)).thenReturn(Optional.of(attempt));

        QuizSubmitRequest request = QuizSubmitRequest.builder().answers(List.of()).build();

        assertThrows(BadRequestException.class,
                () -> quizAttemptService.submitQuiz("student@quizmaster.com", 204L, request));
    }

    @Test
    @DisplayName("Submit Quiz - All Incorrect (0% Score, Failed)")
    void testSubmitQuiz_AllIncorrect_Failed() {
        User student = User.builder().id(10L).email("student@quizmaster.com").build();

        Option opt1 = Option.builder().id(1L).optionText("A").isCorrect(true).build();
        Option opt2 = Option.builder().id(2L).optionText("B").isCorrect(false).build();
        Question q1 = Question.builder().id(10L).marks(5).options(List.of(opt1, opt2)).build();

        Quiz quiz = Quiz.builder().id(50L).passingPercentage(50.0).questions(List.of(q1)).build();

        QuizAttempt attempt = QuizAttempt.builder()
                .id(205L)
                .user(student)
                .quiz(quiz)
                .status(AttemptStatus.IN_PROGRESS)
                .startedAt(LocalDateTime.now().minusMinutes(2))
                .expiresAt(LocalDateTime.now().plusMinutes(10))
                .answers(new ArrayList<>())
                .build();

        when(userRepository.findByEmailIgnoreCase("student@quizmaster.com")).thenReturn(Optional.of(student));
        when(quizAttemptRepository.findByIdAndUserId(205L, 10L)).thenReturn(Optional.of(attempt));
        when(quizAttemptRepository.save(any(QuizAttempt.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Submit wrong option ID (opt2)
        QuizSubmitRequest request = QuizSubmitRequest.builder()
                .answers(List.of(QuestionAnswerRequest.builder().questionId(10L).selectedOptionId(2L).build()))
                .build();

        QuizResultResponse result = quizAttemptService.submitQuiz("student@quizmaster.com", 205L, request);

        assertNotNull(result);
        assertEquals(0, result.getScore());
        assertEquals(5, result.getTotalMarks());
        assertEquals(0.0, result.getPercentage());
        assertFalse(result.getPassed());
        assertEquals(0, result.getCorrectAnswers());
        assertEquals(1, result.getIncorrectAnswers());
        assertEquals(0, result.getUnanswered());
    }

    @Test
    @DisplayName("Submit Quiz - Different Question Marks (Q1=10, Q2=20, Q3=30) Correctly Weighted")
    void testSubmitQuiz_DifferentQuestionMarks() {
        User student = User.builder().id(10L).email("student@quizmaster.com").build();

        Option opt1Correct = Option.builder().id(1L).isCorrect(true).build();
        Option opt1Wrong = Option.builder().id(2L).isCorrect(false).build();
        Question q1 = Question.builder().id(10L).marks(10).options(List.of(opt1Correct, opt1Wrong)).build();

        Option opt2Correct = Option.builder().id(3L).isCorrect(true).build();
        Option opt2Wrong = Option.builder().id(4L).isCorrect(false).build();
        Question q2 = Question.builder().id(20L).marks(20).options(List.of(opt2Correct, opt2Wrong)).build();

        Option opt3Correct = Option.builder().id(5L).isCorrect(true).build();
        Option opt3Wrong = Option.builder().id(6L).isCorrect(false).build();
        Question q3 = Question.builder().id(30L).marks(30).options(List.of(opt3Correct, opt3Wrong)).build();

        Quiz quiz = Quiz.builder()
                .id(50L)
                .passingPercentage(50.0)
                .questions(List.of(q1, q2, q3))
                .build();

        QuizAttempt attempt = QuizAttempt.builder()
                .id(206L)
                .user(student)
                .quiz(quiz)
                .status(AttemptStatus.IN_PROGRESS)
                .startedAt(LocalDateTime.now().minusMinutes(5))
                .expiresAt(LocalDateTime.now().plusMinutes(25))
                .answers(new ArrayList<>())
                .build();

        when(userRepository.findByEmailIgnoreCase("student@quizmaster.com")).thenReturn(Optional.of(student));
        when(quizAttemptRepository.findByIdAndUserId(206L, 10L)).thenReturn(Optional.of(attempt));
        when(quizAttemptRepository.save(any(QuizAttempt.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Answer Q1 (10 marks) correct, Q2 (20 marks) correct, Q3 (30 marks) wrong
        QuizSubmitRequest request = QuizSubmitRequest.builder()
                .answers(List.of(
                        QuestionAnswerRequest.builder().questionId(10L).selectedOptionId(1L).build(),
                        QuestionAnswerRequest.builder().questionId(20L).selectedOptionId(3L).build(),
                        QuestionAnswerRequest.builder().questionId(30L).selectedOptionId(6L).build()
                ))
                .build();

        QuizResultResponse result = quizAttemptService.submitQuiz("student@quizmaster.com", 206L, request);

        assertNotNull(result);
        assertEquals(30, result.getScore()); // 10 + 20 = 30
        assertEquals(60, result.getTotalMarks()); // 10 + 20 + 30 = 60
        assertEquals(50.0, result.getPercentage()); // 30 / 60 * 100 = 50.0%
        assertTrue(result.getPassed()); // 50.0 >= 50.0 threshold
        assertEquals(2, result.getCorrectAnswers());
        assertEquals(1, result.getIncorrectAnswers());
        assertEquals(0, result.getUnanswered());
    }
}
