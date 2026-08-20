package com.dailycodework.QuizeMaster.service;

import com.dailycodework.QuizeMaster.dto.ResultReviewResponse;
import com.dailycodework.QuizeMaster.dto.ResultSummaryResponse;
import com.dailycodework.QuizeMaster.entity.AttemptStatus;
import com.dailycodework.QuizeMaster.entity.Category;
import com.dailycodework.QuizeMaster.entity.Difficulty;
import com.dailycodework.QuizeMaster.entity.Option;
import com.dailycodework.QuizeMaster.entity.Question;
import com.dailycodework.QuizeMaster.entity.Quiz;
import com.dailycodework.QuizeMaster.entity.QuizAnswer;
import com.dailycodework.QuizeMaster.entity.QuizAttempt;
import com.dailycodework.QuizeMaster.entity.User;
import com.dailycodework.QuizeMaster.exception.BadRequestException;
import com.dailycodework.QuizeMaster.exception.ResourceNotFoundException;
import com.dailycodework.QuizeMaster.repository.QuizAnswerRepository;
import com.dailycodework.QuizeMaster.repository.QuizAttemptRepository;
import com.dailycodework.QuizeMaster.repository.UserRepository;
import com.dailycodework.QuizeMaster.service.impl.ResultServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResultServiceTest {

    @Mock
    private QuizAttemptRepository quizAttemptRepository;

    @Mock
    private QuizAnswerRepository quizAnswerRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ResultServiceImpl resultService;

    @Test
    @DisplayName("Get Student Result - Success for Completed Attempt")
    void testGetStudentResult_Success() {
        User student = User.builder().id(10L).email("student@quizmaster.com").build();
        Quiz quiz = Quiz.builder().id(1L).title("Java Quiz").passingPercentage(70.0).build();

        QuizAttempt attempt = QuizAttempt.builder()
                .id(100L)
                .user(student)
                .quiz(quiz)
                .attemptNumber(1)
                .status(AttemptStatus.COMPLETED)
                .score(18)
                .totalMarks(20)
                .percentage(90.0)
                .passed(true)
                .correctAnswers(9)
                .incorrectAnswers(1)
                .unanswered(0)
                .timeTakenSeconds(300)
                .startedAt(LocalDateTime.now().minusMinutes(5))
                .completedAt(LocalDateTime.now())
                .build();

        when(userRepository.findByEmailIgnoreCase("student@quizmaster.com")).thenReturn(Optional.of(student));
        when(quizAttemptRepository.findByIdAndUserId(100L, 10L)).thenReturn(Optional.of(attempt));

        ResultSummaryResponse response = resultService.getStudentResult("student@quizmaster.com", 100L);

        assertNotNull(response);
        assertEquals(100L, response.getAttemptId());
        assertEquals("Java Quiz", response.getQuizTitle());
        assertEquals(90.0, response.getPercentage());
        assertTrue(response.getPassed());
    }

    @Test
    @DisplayName("Get Student Result - Throws BadRequestException when in-progress")
    void testGetStudentResult_InProgress() {
        User student = User.builder().id(10L).email("student@quizmaster.com").build();
        QuizAttempt attempt = QuizAttempt.builder()
                .id(101L)
                .user(student)
                .status(AttemptStatus.IN_PROGRESS)
                .expiresAt(LocalDateTime.now().plusMinutes(10))
                .build();

        when(userRepository.findByEmailIgnoreCase("student@quizmaster.com")).thenReturn(Optional.of(student));
        when(quizAttemptRepository.findByIdAndUserId(101L, 10L)).thenReturn(Optional.of(attempt));

        assertThrows(BadRequestException.class,
                () -> resultService.getStudentResult("student@quizmaster.com", 101L));
    }

    @Test
    @DisplayName("Get Student Result - Throws ResourceNotFoundException when non-existent or wrong owner")
    void testGetStudentResult_NotFound() {
        User student = User.builder().id(10L).email("student@quizmaster.com").build();

        when(userRepository.findByEmailIgnoreCase("student@quizmaster.com")).thenReturn(Optional.of(student));
        when(quizAttemptRepository.findByIdAndUserId(999L, 10L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> resultService.getStudentResult("student@quizmaster.com", 999L));
    }

    @Test
    @DisplayName("Get Student Review - Returns Detailed Question Results, Options and Explanations")
    void testGetStudentReview_Success() {
        User student = User.builder().id(10L).email("student@quizmaster.com").build();

        Option opt1 = Option.builder().id(1L).optionText("Java").isCorrect(true).build();
        Option opt2 = Option.builder().id(2L).optionText("C").isCorrect(false).build();

        Question q1 = Question.builder()
                .id(10L)
                .questionText("Which language?")
                .marks(5)
                .explanation("Java is OOP")
                .options(List.of(opt1, opt2))
                .build();

        Quiz quiz = Quiz.builder()
                .id(1L)
                .title("Java Basics")
                .passingPercentage(70.0)
                .questions(List.of(q1))
                .build();

        QuizAttempt attempt = QuizAttempt.builder()
                .id(100L)
                .user(student)
                .quiz(quiz)
                .attemptNumber(1)
                .status(AttemptStatus.COMPLETED)
                .score(5)
                .totalMarks(5)
                .percentage(100.0)
                .passed(true)
                .startedAt(LocalDateTime.now().minusMinutes(2))
                .completedAt(LocalDateTime.now())
                .build();

        QuizAnswer answer1 = QuizAnswer.builder()
                .attempt(attempt)
                .question(q1)
                .selectedOption(opt1)
                .isCorrect(true)
                .marksObtained(5)
                .build();

        when(userRepository.findByEmailIgnoreCase("student@quizmaster.com")).thenReturn(Optional.of(student));
        when(quizAttemptRepository.findByIdAndUserId(100L, 10L)).thenReturn(Optional.of(attempt));
        when(quizAnswerRepository.findByAttemptId(100L)).thenReturn(List.of(answer1));

        ResultReviewResponse review = resultService.getStudentReview("student@quizmaster.com", 100L);

        assertNotNull(review);
        assertEquals(1, review.getQuestions().size());
        assertEquals("Which language?", review.getQuestions().get(0).getQuestionText());
        assertEquals("Java", review.getQuestions().get(0).getSelectedOptionText());
        assertEquals("Java", review.getQuestions().get(0).getCorrectOptionText());
        assertEquals("Java is OOP", review.getQuestions().get(0).getExplanation());
        assertTrue(review.getQuestions().get(0).getIsCorrect());
    }

    @Test
    @DisplayName("Get Admin Review - Returns Review for Any Attempt")
    void testGetAdminReview_Success() {
        Quiz quiz = Quiz.builder().id(1L).title("Java Basics").build();
        QuizAttempt attempt = QuizAttempt.builder()
                .id(100L)
                .quiz(quiz)
                .status(AttemptStatus.COMPLETED)
                .score(10)
                .totalMarks(10)
                .build();

        when(quizAttemptRepository.findById(100L)).thenReturn(Optional.of(attempt));
        when(quizAnswerRepository.findByAttemptId(100L)).thenReturn(List.of());

        ResultReviewResponse response = resultService.getAdminReview(100L);

        assertNotNull(response);
        assertEquals(100L, response.getSummary().getAttemptId());
    }
}
