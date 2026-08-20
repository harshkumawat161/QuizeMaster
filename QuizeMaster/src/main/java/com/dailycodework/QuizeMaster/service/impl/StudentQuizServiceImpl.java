package com.dailycodework.QuizeMaster.service.impl;

import com.dailycodework.QuizeMaster.dto.PageResponse;
import com.dailycodework.QuizeMaster.dto.StudentOptionResponse;
import com.dailycodework.QuizeMaster.dto.StudentQuestionResponse;
import com.dailycodework.QuizeMaster.dto.StudentQuizDetailResponse;
import com.dailycodework.QuizeMaster.dto.StudentQuizSummaryResponse;
import com.dailycodework.QuizeMaster.entity.Difficulty;
import com.dailycodework.QuizeMaster.entity.Question;
import com.dailycodework.QuizeMaster.entity.Quiz;
import com.dailycodework.QuizeMaster.entity.QuizStatus;
import com.dailycodework.QuizeMaster.entity.User;
import com.dailycodework.QuizeMaster.exception.ResourceNotFoundException;
import com.dailycodework.QuizeMaster.repository.QuestionRepository;
import com.dailycodework.QuizeMaster.repository.QuizAttemptRepository;
import com.dailycodework.QuizeMaster.repository.QuizRepository;
import com.dailycodework.QuizeMaster.repository.StudentQuizSpecification;
import com.dailycodework.QuizeMaster.repository.UserRepository;
import com.dailycodework.QuizeMaster.service.StudentQuizService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentQuizServiceImpl implements StudentQuizService {

    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;
    private final QuizAttemptRepository quizAttemptRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<StudentQuizSummaryResponse> getPublishedQuizzes(
            String studentEmail,
            int page,
            int size,
            String sortBy,
            String sortDir,
            Long categoryId,
            Difficulty difficulty,
            Integer maxDuration,
            String search) {

        User student = userRepository.findByEmailIgnoreCase(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", studentEmail));

        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Specification<Quiz> spec = StudentQuizSpecification.filterPublishedQuizzes(
                categoryId, difficulty, maxDuration, search);

        Page<Quiz> quizPage = quizRepository.findAll(spec, pageable);

        Page<StudentQuizSummaryResponse> mappedPage = quizPage.map(quiz -> {
            long usedAttempts = quizAttemptRepository.countByUserIdAndQuizId(student.getId(), quiz.getId());
            int remainingAttempts = Math.max(0, quiz.getMaxAttempts() - (int) usedAttempts);
            int totalQuestions = quiz.getQuestions() != null ? quiz.getQuestions().size() : 0;
            int totalMarks = quiz.getQuestions() != null
                    ? quiz.getQuestions().stream().mapToInt(Question::getMarks).sum()
                    : 0;

            return StudentQuizSummaryResponse.builder()
                    .id(quiz.getId())
                    .title(quiz.getTitle())
                    .description(quiz.getDescription())
                    .categoryId(quiz.getCategory() != null ? quiz.getCategory().getId() : null)
                    .categoryName(quiz.getCategory() != null ? quiz.getCategory().getName() : null)
                    .difficulty(quiz.getDifficulty())
                    .duration(quiz.getDuration())
                    .passingPercentage(quiz.getPassingPercentage())
                    .maxAttempts(quiz.getMaxAttempts())
                    .totalQuestions(totalQuestions)
                    .totalMarks(totalMarks)
                    .thumbnailUrl(quiz.getThumbnailUrl())
                    .remainingAttempts(remainingAttempts)
                    .createdAt(quiz.getCreatedAt())
                    .build();
        });

        return PageResponse.of(mappedPage);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentQuizDetailResponse getPublishedQuizById(String studentEmail, Long quizId) {
        User student = userRepository.findByEmailIgnoreCase(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", studentEmail));

        Quiz quiz = quizRepository.findById(quizId)
                .filter(q -> q.getStatus() == QuizStatus.PUBLISHED)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz", "id", quizId));

        long usedAttempts = quizAttemptRepository.countByUserIdAndQuizId(student.getId(), quiz.getId());
        int remainingAttempts = Math.max(0, quiz.getMaxAttempts() - (int) usedAttempts);

        List<Question> questions = questionRepository.findByQuizId(quiz.getId());
        int totalQuestions = questions.size();
        int totalMarks = questions.stream().mapToInt(Question::getMarks).sum();

        List<StudentQuestionResponse> questionResponses = questions.stream()
                .map(q -> StudentQuestionResponse.builder()
                        .id(q.getId())
                        .questionText(q.getQuestionText())
                        .marks(q.getMarks())
                        .difficulty(q.getDifficulty())
                        .questionType(q.getQuestionType())
                        .options(q.getOptions() != null
                                ? q.getOptions().stream()
                                .map(opt -> StudentOptionResponse.builder()
                                        .id(opt.getId())
                                        .optionText(opt.getOptionText())
                                        .build()) // Strictly NO isCorrect
                                .toList()
                                : List.of())
                        .build()) // Strictly NO explanation
                .toList();

        return StudentQuizDetailResponse.builder()
                .id(quiz.getId())
                .title(quiz.getTitle())
                .description(quiz.getDescription())
                .categoryId(quiz.getCategory() != null ? quiz.getCategory().getId() : null)
                .categoryName(quiz.getCategory() != null ? quiz.getCategory().getName() : null)
                .difficulty(quiz.getDifficulty())
                .duration(quiz.getDuration())
                .passingPercentage(quiz.getPassingPercentage())
                .maxAttempts(quiz.getMaxAttempts())
                .totalQuestions(totalQuestions)
                .totalMarks(totalMarks)
                .thumbnailUrl(quiz.getThumbnailUrl())
                .remainingAttempts(remainingAttempts)
                .questions(questionResponses)
                .createdAt(quiz.getCreatedAt())
                .build();
    }
}
