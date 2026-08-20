package com.dailycodework.QuizeMaster;

import com.dailycodework.QuizeMaster.entity.Category;
import com.dailycodework.QuizeMaster.entity.Difficulty;
import com.dailycodework.QuizeMaster.entity.Option;
import com.dailycodework.QuizeMaster.entity.Question;
import com.dailycodework.QuizeMaster.entity.QuestionType;
import com.dailycodework.QuizeMaster.entity.Quiz;
import com.dailycodework.QuizeMaster.entity.QuizStatus;
import com.dailycodework.QuizeMaster.repository.CategoryRepository;
import com.dailycodework.QuizeMaster.repository.OptionRepository;
import com.dailycodework.QuizeMaster.repository.QuestionRepository;
import com.dailycodework.QuizeMaster.repository.QuizRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class QuizeMasterApplicationTests {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private OptionRepository optionRepository;

    @Test
    void contextLoads() {
        assertNotNull(categoryRepository);
        assertNotNull(quizRepository);
        assertNotNull(questionRepository);
        assertNotNull(optionRepository);
    }

    @Test
    @Transactional
    @DisplayName("Should successfully create and retrieve Category, Quiz, Question, and Options")
    void testEntityHierarchyAndRepositories() {
        // 1. Create Category
        Category category = Category.builder()
                .name("Java Programming")
                .description("Core and Advanced Java questions")
                .build();
        Category savedCategory = categoryRepository.save(category);
        assertNotNull(savedCategory.getId());
        assertNotNull(savedCategory.getCreatedAt());

        // 2. Create Quiz
        Quiz quiz = Quiz.builder()
                .title("Java Basics 101")
                .description("Test your basic knowledge of Java syntax and OOP")
                .category(savedCategory)
                .difficulty(Difficulty.EASY)
                .duration(30)
                .passingPercentage(70.0)
                .maxAttempts(3)
                .status(QuizStatus.PUBLISHED)
                .thumbnailUrl("https://example.com/java-quiz.png")
                .build();
        Quiz savedQuiz = quizRepository.save(quiz);
        assertNotNull(savedQuiz.getId());
        assertEquals("Java Basics 101", savedQuiz.getTitle());
        assertEquals(Difficulty.EASY, savedQuiz.getDifficulty());

        // 3. Create Question
        Question question = Question.builder()
                .questionText("What is the default value of boolean in Java?")
                .marks(2)
                .explanation("In Java, primitive boolean fields default to false.")
                .difficulty(Difficulty.EASY)
                .questionType(QuestionType.MULTIPLE_CHOICE)
                .quiz(savedQuiz)
                .build();
        Question savedQuestion = questionRepository.save(question);
        assertNotNull(savedQuestion.getId());

        // 4. Create Options
        Option opt1 = Option.builder()
                .optionText("true")
                .isCorrect(false)
                .question(savedQuestion)
                .build();

        Option opt2 = Option.builder()
                .optionText("false")
                .isCorrect(true)
                .question(savedQuestion)
                .build();

        Option opt3 = Option.builder()
                .optionText("null")
                .isCorrect(false)
                .question(savedQuestion)
                .build();

        optionRepository.saveAll(List.of(opt1, opt2, opt3));

        // 5. Query Repositories
        Optional<Category> foundCategory = categoryRepository.findByName("Java Programming");
        assertTrue(foundCategory.isPresent());

        List<Quiz> quizzes = quizRepository.findByCategoryId(savedCategory.getId());
        assertEquals(1, quizzes.size());

        List<Question> questions = questionRepository.findByQuizId(savedQuiz.getId());
        assertEquals(1, questions.size());

        List<Option> options = optionRepository.findByQuestionId(savedQuestion.getId());
        assertEquals(3, options.size());

        List<Option> correctOptions = optionRepository.findByQuestionIdAndIsCorrectTrue(savedQuestion.getId());
        assertEquals(1, correctOptions.size());
        assertEquals("false", correctOptions.get(0).getOptionText());
    }
}
