package com.dailycodework.QuizeMaster.service.impl;

import com.dailycodework.QuizeMaster.dto.PageResponse;
import com.dailycodework.QuizeMaster.dto.QuizCreateRequest;
import com.dailycodework.QuizeMaster.dto.QuizResponse;
import com.dailycodework.QuizeMaster.dto.QuizUpdateRequest;
import com.dailycodework.QuizeMaster.entity.Category;
import com.dailycodework.QuizeMaster.entity.Difficulty;
import com.dailycodework.QuizeMaster.entity.Question;
import com.dailycodework.QuizeMaster.entity.Quiz;
import com.dailycodework.QuizeMaster.entity.QuizStatus;
import com.dailycodework.QuizeMaster.exception.BadRequestException;
import com.dailycodework.QuizeMaster.exception.ResourceNotFoundException;
import com.dailycodework.QuizeMaster.repository.CategoryRepository;
import com.dailycodework.QuizeMaster.repository.QuestionRepository;
import com.dailycodework.QuizeMaster.repository.QuizRepository;
import com.dailycodework.QuizeMaster.repository.QuizSpecification;
import com.dailycodework.QuizeMaster.service.QuizService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class QuizServiceImpl implements QuizService {

    private final QuizRepository quizRepository;
    private final CategoryRepository categoryRepository;
    private final QuestionRepository questionRepository;

    @Override
    @Transactional
    public QuizResponse createQuiz(QuizCreateRequest request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));

        Quiz quiz = Quiz.builder()
                .title(request.getTitle().trim())
                .description(request.getDescription() != null ? request.getDescription().trim() : null)
                .category(category)
                .difficulty(request.getDifficulty())
                .duration(request.getDuration())
                .passingPercentage(request.getPassingPercentage())
                .maxAttempts(request.getMaxAttempts())
                .status(QuizStatus.DRAFT)
                .thumbnailUrl(request.getThumbnailUrl() != null ? request.getThumbnailUrl().trim() : null)
                .build();

        Quiz savedQuiz = quizRepository.save(quiz);
        return mapToResponse(savedQuiz);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<QuizResponse> getAllQuizzes(
            int page,
            int size,
            String sortBy,
            String sortDir,
            Long categoryId,
            Difficulty difficulty,
            QuizStatus status,
            String search) {

        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name())
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Specification<Quiz> spec = QuizSpecification.filterQuizzes(categoryId, difficulty, status, search);

        Page<Quiz> quizPage = quizRepository.findAll(spec, pageable);
        Page<QuizResponse> responsePage = quizPage.map(this::mapToResponse);

        return PageResponse.of(responsePage);
    }

    @Override
    @Transactional(readOnly = true)
    public QuizResponse getQuizById(Long id) {
        Quiz quiz = quizRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz", "id", id));
        return mapToResponse(quiz);
    }

    @Override
    @Transactional
    public QuizResponse updateQuiz(Long id, QuizUpdateRequest request) {
        Quiz quiz = quizRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz", "id", id));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));

        quiz.setTitle(request.getTitle().trim());
        quiz.setDescription(request.getDescription() != null ? request.getDescription().trim() : null);
        quiz.setCategory(category);
        quiz.setDifficulty(request.getDifficulty());
        quiz.setDuration(request.getDuration());
        quiz.setPassingPercentage(request.getPassingPercentage());
        quiz.setMaxAttempts(request.getMaxAttempts());
        quiz.setThumbnailUrl(request.getThumbnailUrl() != null ? request.getThumbnailUrl().trim() : null);

        Quiz updatedQuiz = quizRepository.save(quiz);
        return mapToResponse(updatedQuiz);
    }

    @Override
    @Transactional
    public void deleteQuiz(Long id) {
        Quiz quiz = quizRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz", "id", id));
        quizRepository.delete(quiz);
    }

    @Override
    @Transactional
    public QuizResponse publishQuiz(Long id) {
        Quiz quiz = quizRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz", "id", id));

        long questionCount = questionRepository.countByQuizId(id);
        if (questionCount == 0) {
            throw new BadRequestException("Cannot publish quiz with ID " + id + " because it contains zero questions. Please add at least one question before publishing.");
        }

        quiz.setStatus(QuizStatus.PUBLISHED);
        Quiz publishedQuiz = quizRepository.save(quiz);
        return mapToResponse(publishedQuiz);
    }

    @Override
    @Transactional
    public QuizResponse unpublishQuiz(Long id) {
        Quiz quiz = quizRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz", "id", id));

        quiz.setStatus(QuizStatus.UNPUBLISHED);
        Quiz unpublishedQuiz = quizRepository.save(quiz);
        return mapToResponse(unpublishedQuiz);
    }

    private QuizResponse mapToResponse(Quiz quiz) {
        int totalQuestions = quiz.getQuestions() != null ? quiz.getQuestions().size() : 0;
        int totalMarks = quiz.getQuestions() != null
                ? quiz.getQuestions().stream().mapToInt(Question::getMarks).sum()
                : 0;

        return QuizResponse.builder()
                .id(quiz.getId())
                .title(quiz.getTitle())
                .description(quiz.getDescription())
                .categoryId(quiz.getCategory() != null ? quiz.getCategory().getId() : null)
                .categoryName(quiz.getCategory() != null ? quiz.getCategory().getName() : null)
                .difficulty(quiz.getDifficulty())
                .duration(quiz.getDuration())
                .passingPercentage(quiz.getPassingPercentage())
                .maxAttempts(quiz.getMaxAttempts())
                .status(quiz.getStatus())
                .thumbnailUrl(quiz.getThumbnailUrl())
                .totalQuestions(totalQuestions)
                .totalMarks(totalMarks)
                .createdAt(quiz.getCreatedAt())
                .updatedAt(quiz.getUpdatedAt())
                .build();
    }
}
