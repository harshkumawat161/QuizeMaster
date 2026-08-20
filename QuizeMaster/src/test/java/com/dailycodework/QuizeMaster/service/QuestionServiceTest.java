package com.dailycodework.QuizeMaster.service;

import com.dailycodework.QuizeMaster.dto.OptionRequest;
import com.dailycodework.QuizeMaster.dto.QuestionCreateRequest;
import com.dailycodework.QuizeMaster.dto.QuestionResponse;
import com.dailycodework.QuizeMaster.dto.QuestionUpdateRequest;
import com.dailycodework.QuizeMaster.entity.Difficulty;
import com.dailycodework.QuizeMaster.entity.Option;
import com.dailycodework.QuizeMaster.entity.Question;
import com.dailycodework.QuizeMaster.entity.QuestionType;
import com.dailycodework.QuizeMaster.entity.Quiz;
import com.dailycodework.QuizeMaster.entity.QuizStatus;
import com.dailycodework.QuizeMaster.exception.BadRequestException;
import com.dailycodework.QuizeMaster.exception.ResourceNotFoundException;
import com.dailycodework.QuizeMaster.repository.OptionRepository;
import com.dailycodework.QuizeMaster.repository.QuestionRepository;
import com.dailycodework.QuizeMaster.repository.QuizRepository;
import com.dailycodework.QuizeMaster.service.impl.QuestionServiceImpl;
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
class QuestionServiceTest {

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private QuizRepository quizRepository;

    @Mock
    private OptionRepository optionRepository;

    @InjectMocks
    private QuestionServiceImpl questionService;

    @Test
    @DisplayName("Add Question to Quiz - Success with Exactly One Correct Option")
    void testAddQuestionToQuiz_Success() {
        Quiz quiz = Quiz.builder().id(1L).title("Java Quiz").build();

        OptionRequest opt1 = OptionRequest.builder().optionText("Bytecode").isCorrect(true).build();
        OptionRequest opt2 = OptionRequest.builder().optionText("Source code").isCorrect(false).build();
        OptionRequest opt3 = OptionRequest.builder().optionText("Machine code").isCorrect(false).build();

        QuestionCreateRequest request = QuestionCreateRequest.builder()
                .questionText("What does javac produce?")
                .marks(2)
                .explanation("Javac produces bytecode .class files.")
                .difficulty(Difficulty.EASY)
                .options(List.of(opt1, opt2, opt3))
                .build();

        Question savedQuestion = Question.builder()
                .id(100L)
                .questionText("What does javac produce?")
                .marks(2)
                .explanation("Javac produces bytecode .class files.")
                .difficulty(Difficulty.EASY)
                .questionType(QuestionType.MULTIPLE_CHOICE)
                .quiz(quiz)
                .options(new ArrayList<>())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));
        when(questionRepository.save(any(Question.class))).thenReturn(savedQuestion);

        QuestionResponse response = questionService.addQuestionToQuiz(1L, request);

        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals("What does javac produce?", response.getQuestionText());
        verify(questionRepository, times(1)).save(any(Question.class));
    }

    @Test
    @DisplayName("Add Question to Quiz - Fails when Quiz Not Found")
    void testAddQuestionToQuiz_QuizNotFound() {
        OptionRequest opt1 = OptionRequest.builder().optionText("A").isCorrect(true).build();
        OptionRequest opt2 = OptionRequest.builder().optionText("B").isCorrect(false).build();

        QuestionCreateRequest request = QuestionCreateRequest.builder()
                .questionText("Sample Question?")
                .marks(1)
                .difficulty(Difficulty.EASY)
                .options(List.of(opt1, opt2))
                .build();

        when(quizRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> questionService.addQuestionToQuiz(999L, request));
        verify(questionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Add Question to Quiz - Fails when Zero Correct Options")
    void testAddQuestionToQuiz_ZeroCorrectOptions() {
        Quiz quiz = Quiz.builder().id(1L).build();

        OptionRequest opt1 = OptionRequest.builder().optionText("A").isCorrect(false).build();
        OptionRequest opt2 = OptionRequest.builder().optionText("B").isCorrect(false).build();

        QuestionCreateRequest request = QuestionCreateRequest.builder()
                .questionText("Sample Question?")
                .marks(1)
                .difficulty(Difficulty.EASY)
                .options(List.of(opt1, opt2))
                .build();

        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));

        BadRequestException ex = assertThrows(BadRequestException.class, () -> questionService.addQuestionToQuiz(1L, request));
        assertTrue(ex.getMessage().contains("No correct option was provided"));
        verify(questionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Add Question to Quiz - Fails when Multiple Correct Options for MCQ")
    void testAddQuestionToQuiz_MultipleCorrectOptions() {
        Quiz quiz = Quiz.builder().id(1L).build();

        OptionRequest opt1 = OptionRequest.builder().optionText("A").isCorrect(true).build();
        OptionRequest opt2 = OptionRequest.builder().optionText("B").isCorrect(true).build();

        QuestionCreateRequest request = QuestionCreateRequest.builder()
                .questionText("Sample Question?")
                .marks(1)
                .difficulty(Difficulty.EASY)
                .options(List.of(opt1, opt2))
                .build();

        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));

        BadRequestException ex = assertThrows(BadRequestException.class, () -> questionService.addQuestionToQuiz(1L, request));
        assertTrue(ex.getMessage().contains("Found 2 correct options"));
        verify(questionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Add Question to Quiz - Fails when Less than 2 Options")
    void testAddQuestionToQuiz_LessThan2Options() {
        Quiz quiz = Quiz.builder().id(1L).build();

        OptionRequest opt1 = OptionRequest.builder().optionText("A").isCorrect(true).build();

        QuestionCreateRequest request = QuestionCreateRequest.builder()
                .questionText("Sample Question?")
                .marks(1)
                .difficulty(Difficulty.EASY)
                .options(List.of(opt1))
                .build();

        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));

        BadRequestException ex = assertThrows(BadRequestException.class, () -> questionService.addQuestionToQuiz(1L, request));
        assertTrue(ex.getMessage().contains("at least 2 options"));
        verify(questionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Get Questions by Quiz ID - Success")
    void testGetQuestionsByQuizId_Success() {
        Quiz quiz = Quiz.builder().id(1L).title("Java Quiz").build();
        Question q1 = Question.builder().id(101L).questionText("Question 1").quiz(quiz).options(new ArrayList<>()).build();

        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));
        when(questionRepository.findByQuizId(1L)).thenReturn(List.of(q1));

        List<QuestionResponse> result = questionService.getQuestionsByQuizId(1L);

        assertEquals(1, result.size());
        assertEquals(101L, result.get(0).getId());
    }

    @Test
    @DisplayName("Get Question by ID - Success")
    void testGetQuestionById_Success() {
        Question q = Question.builder().id(10L).questionText("Test question").options(new ArrayList<>()).build();

        when(questionRepository.findById(10L)).thenReturn(Optional.of(q));

        QuestionResponse response = questionService.getQuestionById(10L);

        assertNotNull(response);
        assertEquals(10L, response.getId());
    }

    @Test
    @DisplayName("Get Question by ID - Not Found")
    void testGetQuestionById_NotFound() {
        when(questionRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> questionService.getQuestionById(999L));
    }

    @Test
    @DisplayName("Update Question - Success")
    void testUpdateQuestion_Success() {
        Question existingQuestion = Question.builder()
                .id(1L)
                .questionText("Old Text")
                .marks(1)
                .difficulty(Difficulty.EASY)
                .options(new ArrayList<>())
                .build();

        OptionRequest opt1 = OptionRequest.builder().optionText("New Opt 1").isCorrect(true).build();
        OptionRequest opt2 = OptionRequest.builder().optionText("New Opt 2").isCorrect(false).build();

        QuestionUpdateRequest updateRequest = QuestionUpdateRequest.builder()
                .questionText("New Text")
                .marks(3)
                .difficulty(Difficulty.HARD)
                .options(List.of(opt1, opt2))
                .build();

        when(questionRepository.findById(1L)).thenReturn(Optional.of(existingQuestion));
        when(questionRepository.save(any(Question.class))).thenReturn(existingQuestion);

        QuestionResponse response = questionService.updateQuestion(1L, updateRequest);

        assertNotNull(response);
        assertEquals("New Text", existingQuestion.getQuestionText());
        assertEquals(3, existingQuestion.getMarks());
        assertEquals(Difficulty.HARD, existingQuestion.getDifficulty());
    }

    @Test
    @DisplayName("Delete Question - Success and Unpublishes Quiz if last question deleted")
    void testDeleteQuestion_Success() {
        Quiz quiz = Quiz.builder().id(5L).status(QuizStatus.PUBLISHED).build();
        Question question = Question.builder().id(10L).quiz(quiz).build();

        when(questionRepository.findById(10L)).thenReturn(Optional.of(question));
        doNothing().when(questionRepository).delete(question);
        when(questionRepository.countByQuizId(5L)).thenReturn(0L);

        questionService.deleteQuestion(10L);

        verify(questionRepository, times(1)).delete(question);
        assertEquals(QuizStatus.UNPUBLISHED, quiz.getStatus());
        verify(quizRepository, times(1)).save(quiz);
    }
}
