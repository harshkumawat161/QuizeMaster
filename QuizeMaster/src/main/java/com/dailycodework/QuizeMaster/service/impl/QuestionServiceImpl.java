package com.dailycodework.QuizeMaster.service.impl;

import com.dailycodework.QuizeMaster.dto.OptionRequest;
import com.dailycodework.QuizeMaster.dto.OptionResponse;
import com.dailycodework.QuizeMaster.dto.QuestionCreateRequest;
import com.dailycodework.QuizeMaster.dto.QuestionResponse;
import com.dailycodework.QuizeMaster.dto.QuestionUpdateRequest;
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
import com.dailycodework.QuizeMaster.service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionServiceImpl implements QuestionService {

    private final QuestionRepository questionRepository;
    private final QuizRepository quizRepository;
    private final OptionRepository optionRepository;

    @Override
    @Transactional
    public QuestionResponse addQuestionToQuiz(Long quizId, QuestionCreateRequest request) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz", "id", quizId));

        validateOptions(request.getOptions(), request.getQuestionType());

        Question question = Question.builder()
                .questionText(request.getQuestionText().trim())
                .marks(request.getMarks())
                .explanation(request.getExplanation() != null ? request.getExplanation().trim() : null)
                .difficulty(request.getDifficulty())
                .questionType(request.getQuestionType() != null ? request.getQuestionType() : QuestionType.MULTIPLE_CHOICE)
                .quiz(quiz)
                .options(new ArrayList<>())
                .build();

        for (OptionRequest optReq : request.getOptions()) {
            Option option = Option.builder()
                    .optionText(optReq.getOptionText().trim())
                    .isCorrect(optReq.getIsCorrect())
                    .question(question)
                    .build();
            question.getOptions().add(option);
        }

        if (quiz.getQuestions() != null) {
            quiz.getQuestions().add(question);
        }

        Question savedQuestion = questionRepository.save(question);
        return mapToResponse(savedQuestion);
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuestionResponse> getQuestionsByQuizId(Long quizId) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz", "id", quizId));

        List<Question> questions = questionRepository.findByQuizId(quiz.getId());
        return questions.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public QuestionResponse getQuestionById(Long id) {
        Question question = questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question", "id", id));
        return mapToResponse(question);
    }

    @Override
    @Transactional
    public QuestionResponse updateQuestion(Long id, QuestionUpdateRequest request) {
        Question question = questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question", "id", id));

        validateOptions(request.getOptions(), request.getQuestionType());

        question.setQuestionText(request.getQuestionText().trim());
        question.setMarks(request.getMarks());
        question.setExplanation(request.getExplanation() != null ? request.getExplanation().trim() : null);
        question.setDifficulty(request.getDifficulty());
        if (request.getQuestionType() != null) {
            question.setQuestionType(request.getQuestionType());
        }

        // Replace options
        question.getOptions().clear();
        for (OptionRequest optReq : request.getOptions()) {
            Option option = Option.builder()
                    .optionText(optReq.getOptionText().trim())
                    .isCorrect(optReq.getIsCorrect())
                    .question(question)
                    .build();
            question.getOptions().add(option);
        }

        Question updatedQuestion = questionRepository.save(question);
        return mapToResponse(updatedQuestion);
    }

    @Override
    @Transactional
    public void deleteQuestion(Long id) {
        Question question = questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question", "id", id));

        Quiz quiz = question.getQuiz();
        questionRepository.delete(question);

        // Safeguard: If the deleted question was the last question of a PUBLISHED quiz, unpublish it
        if (quiz != null && quiz.getStatus() == QuizStatus.PUBLISHED) {
            long remainingQuestions = questionRepository.countByQuizId(quiz.getId());
            if (remainingQuestions == 0) {
                quiz.setStatus(QuizStatus.UNPUBLISHED);
                quizRepository.save(quiz);
            }
        }
    }

    private void validateOptions(List<OptionRequest> options, QuestionType questionType) {
        if (options == null || options.size() < 2) {
            throw new BadRequestException("A question must have at least 2 options.");
        }

        if (questionType == null || questionType == QuestionType.MULTIPLE_CHOICE) {
            long correctCount = options.stream()
                    .filter(opt -> Boolean.TRUE.equals(opt.getIsCorrect()))
                    .count();

            if (correctCount == 0) {
                throw new BadRequestException("A multiple-choice question must have exactly one correct option. No correct option was provided.");
            }
            if (correctCount > 1) {
                throw new BadRequestException("A multiple-choice question must have exactly one correct option. Found " + correctCount + " correct options.");
            }
        }
    }

    private QuestionResponse mapToResponse(Question question) {
        List<OptionResponse> optionResponses = question.getOptions() != null
                ? question.getOptions().stream()
                .map(opt -> OptionResponse.builder()
                        .id(opt.getId())
                        .optionText(opt.getOptionText())
                        .isCorrect(opt.getIsCorrect())
                        .build())
                .toList()
                : List.of();

        return QuestionResponse.builder()
                .id(question.getId())
                .quizId(question.getQuiz() != null ? question.getQuiz().getId() : null)
                .quizTitle(question.getQuiz() != null ? question.getQuiz().getTitle() : null)
                .questionText(question.getQuestionText())
                .marks(question.getMarks())
                .explanation(question.getExplanation())
                .difficulty(question.getDifficulty())
                .questionType(question.getQuestionType())
                .options(optionResponses)
                .createdAt(question.getCreatedAt())
                .updatedAt(question.getUpdatedAt())
                .build();
    }
}
