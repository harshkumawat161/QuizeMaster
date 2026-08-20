package com.dailycodework.QuizeMaster.service.impl;

import com.dailycodework.QuizeMaster.dto.OptionReviewResponse;
import com.dailycodework.QuizeMaster.dto.QuestionReviewResponse;
import com.dailycodework.QuizeMaster.dto.ResultReviewResponse;
import com.dailycodework.QuizeMaster.dto.ResultSummaryResponse;
import com.dailycodework.QuizeMaster.entity.AttemptStatus;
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
import com.dailycodework.QuizeMaster.service.ResultService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ResultServiceImpl implements ResultService {

    private final QuizAttemptRepository quizAttemptRepository;
    private final QuizAnswerRepository quizAnswerRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public ResultSummaryResponse getStudentResult(String studentEmail, Long attemptId) {
        User student = userRepository.findByEmailIgnoreCase(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", studentEmail));

        QuizAttempt attempt = quizAttemptRepository.findByIdAndUserId(attemptId, student.getId())
                .orElseThrow(() -> new ResourceNotFoundException("QuizAttempt", "id", attemptId));

        validateAttemptFinished(attempt);

        return mapToSummary(attempt);
    }

    @Override
    @Transactional(readOnly = true)
    public ResultReviewResponse getStudentReview(String studentEmail, Long attemptId) {
        User student = userRepository.findByEmailIgnoreCase(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", studentEmail));

        QuizAttempt attempt = quizAttemptRepository.findByIdAndUserId(attemptId, student.getId())
                .orElseThrow(() -> new ResourceNotFoundException("QuizAttempt", "id", attemptId));

        validateAttemptFinished(attempt);

        return buildReviewResponse(attempt);
    }

    @Override
    @Transactional(readOnly = true)
    public ResultReviewResponse getAdminReview(Long attemptId) {
        QuizAttempt attempt = quizAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("QuizAttempt", "id", attemptId));

        return buildReviewResponse(attempt);
    }

    private void validateAttemptFinished(QuizAttempt attempt) {
        if (attempt.getStatus() == AttemptStatus.IN_PROGRESS) {
            if (LocalDateTime.now().isAfter(attempt.getExpiresAt())) {
                attempt.setStatus(AttemptStatus.TIME_EXPIRED);
                attempt.setCompletedAt(attempt.getExpiresAt());
                quizAttemptRepository.save(attempt);
            } else {
                throw new BadRequestException("Quiz attempt is currently in progress. Results and reviews are only available once completed or expired.");
            }
        }
    }

    private ResultReviewResponse buildReviewResponse(QuizAttempt attempt) {
        ResultSummaryResponse summary = mapToSummary(attempt);
        Quiz quiz = attempt.getQuiz();

        List<QuizAnswer> answers = quizAnswerRepository.findByAttemptId(attempt.getId());
        Map<Long, QuizAnswer> answerMap = new HashMap<>();
        for (QuizAnswer ans : answers) {
            if (ans.getQuestion() != null) {
                answerMap.put(ans.getQuestion().getId(), ans);
            }
        }

        List<QuestionReviewResponse> questionReviews = new ArrayList<>();
        List<Question> questions = quiz != null && quiz.getQuestions() != null
                ? quiz.getQuestions()
                : List.of();

        for (Question question : questions) {
            QuizAnswer answer = answerMap.get(question.getId());

            Option correctOption = question.getOptions() != null
                    ? question.getOptions().stream()
                    .filter(opt -> Boolean.TRUE.equals(opt.getIsCorrect()))
                    .findFirst()
                    .orElse(null)
                    : null;

            Option selectedOption = answer != null ? answer.getSelectedOption() : null;
            boolean isCorrect = answer != null && Boolean.TRUE.equals(answer.getIsCorrect());
            int marksObtained = answer != null && answer.getMarksObtained() != null ? answer.getMarksObtained() : 0;

            List<OptionReviewResponse> optionReviews = question.getOptions() != null
                    ? question.getOptions().stream()
                    .map(opt -> OptionReviewResponse.builder()
                            .id(opt.getId())
                            .optionText(opt.getOptionText())
                            .isCorrect(opt.getIsCorrect())
                            .build())
                    .toList()
                    : List.of();

            questionReviews.add(QuestionReviewResponse.builder()
                    .questionId(question.getId())
                    .questionText(question.getQuestionText())
                    .marks(question.getMarks())
                    .marksObtained(marksObtained)
                    .isCorrect(isCorrect)
                    .selectedOptionId(selectedOption != null ? selectedOption.getId() : null)
                    .selectedOptionText(selectedOption != null ? selectedOption.getOptionText() : null)
                    .correctOptionId(correctOption != null ? correctOption.getId() : null)
                    .correctOptionText(correctOption != null ? correctOption.getOptionText() : null)
                    .explanation(question.getExplanation())
                    .options(optionReviews)
                    .build());
        }

        return ResultReviewResponse.builder()
                .summary(summary)
                .questions(questionReviews)
                .build();
    }

    private ResultSummaryResponse mapToSummary(QuizAttempt attempt) {
        Quiz quiz = attempt.getQuiz();
        int totalQuestions = quiz != null && quiz.getQuestions() != null ? quiz.getQuestions().size() : 0;
        double passingPercentage = quiz != null && quiz.getPassingPercentage() != null ? quiz.getPassingPercentage() : 0.0;

        return ResultSummaryResponse.builder()
                .attemptId(attempt.getId())
                .quizId(quiz != null ? quiz.getId() : null)
                .quizTitle(quiz != null ? quiz.getTitle() : null)
                .attemptNumber(attempt.getAttemptNumber())
                .totalQuestions(totalQuestions)
                .correctAnswers(attempt.getCorrectAnswers())
                .incorrectAnswers(attempt.getIncorrectAnswers())
                .unanswered(attempt.getUnanswered())
                .totalMarks(attempt.getTotalMarks())
                .obtainedMarks(attempt.getScore())
                .percentage(attempt.getPercentage())
                .passingPercentage(passingPercentage)
                .passed(attempt.getPassed())
                .status(attempt.getStatus())
                .timeTakenSeconds(attempt.getTimeTakenSeconds())
                .startedAt(attempt.getStartedAt())
                .completedAt(attempt.getCompletedAt())
                .build();
    }
}
