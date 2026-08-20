package com.dailycodework.QuizeMaster.service.impl;

import com.dailycodework.QuizeMaster.dto.AttemptDetailResponse;
import com.dailycodework.QuizeMaster.dto.QuestionAnswerRequest;
import com.dailycodework.QuizeMaster.dto.QuestionResultResponse;
import com.dailycodework.QuizeMaster.dto.QuizResultResponse;
import com.dailycodework.QuizeMaster.dto.QuizStartRequest;
import com.dailycodework.QuizeMaster.dto.QuizStartResponse;
import com.dailycodework.QuizeMaster.dto.QuizSubmitRequest;
import com.dailycodework.QuizeMaster.dto.StudentAttemptSummaryResponse;
import com.dailycodework.QuizeMaster.dto.StudentOptionResponse;
import com.dailycodework.QuizeMaster.dto.StudentQuestionResponse;
import com.dailycodework.QuizeMaster.entity.AttemptStatus;
import com.dailycodework.QuizeMaster.entity.Option;
import com.dailycodework.QuizeMaster.entity.Question;
import com.dailycodework.QuizeMaster.entity.Quiz;
import com.dailycodework.QuizeMaster.entity.QuizAnswer;
import com.dailycodework.QuizeMaster.entity.QuizAttempt;
import com.dailycodework.QuizeMaster.entity.QuizStatus;
import com.dailycodework.QuizeMaster.entity.User;
import com.dailycodework.QuizeMaster.exception.BadRequestException;
import com.dailycodework.QuizeMaster.exception.ResourceNotFoundException;
import com.dailycodework.QuizeMaster.repository.QuizAttemptRepository;
import com.dailycodework.QuizeMaster.repository.QuizRepository;
import com.dailycodework.QuizeMaster.repository.UserRepository;
import com.dailycodework.QuizeMaster.service.QuizAttemptService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class QuizAttemptServiceImpl implements QuizAttemptService {

    private final QuizRepository quizRepository;
    private final UserRepository userRepository;
    private final QuizAttemptRepository quizAttemptRepository;

    @Override
    @Transactional
    public QuizStartResponse startQuiz(String studentEmail, QuizStartRequest request) {
        User student = userRepository.findByEmailIgnoreCase(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", studentEmail));

        Quiz quiz = quizRepository.findById(request.getQuizId())
                .orElseThrow(() -> new ResourceNotFoundException("Quiz", "id", request.getQuizId()));

        if (quiz.getStatus() != QuizStatus.PUBLISHED) {
            throw new BadRequestException("Cannot attempt quiz with ID " + request.getQuizId() + " because it is not published.");
        }

        LocalDateTime now = LocalDateTime.now();

        // 1. Check for any active attempt in progress
        Optional<QuizAttempt> activeAttemptOpt = quizAttemptRepository
                .findFirstByUserIdAndQuizIdAndStatus(student.getId(), quiz.getId(), AttemptStatus.IN_PROGRESS);

        if (activeAttemptOpt.isPresent()) {
            QuizAttempt activeAttempt = activeAttemptOpt.get();
            if (now.isBefore(activeAttempt.getExpiresAt())) {
                throw new BadRequestException("You already have an active in-progress attempt (Attempt #" 
                        + activeAttempt.getAttemptNumber() + ") for this quiz. Please finish or submit your existing attempt.");
            } else {
                // Auto expire previously timed-out attempt
                activeAttempt.setStatus(AttemptStatus.TIME_EXPIRED);
                activeAttempt.setCompletedAt(activeAttempt.getExpiresAt());
                quizAttemptRepository.save(activeAttempt);
            }
        }

        // 2. Check maximum allowed attempts
        long completedOrExistingAttempts = quizAttemptRepository.countByUserIdAndQuizId(student.getId(), quiz.getId());
        if (completedOrExistingAttempts >= quiz.getMaxAttempts()) {
            throw new BadRequestException("You have reached the maximum allowed attempts (" 
                    + quiz.getMaxAttempts() + ") for this quiz.");
        }

        // 3. Authoritative server start and expiration timestamps
        LocalDateTime expiresAt = now.plusMinutes(quiz.getDuration());
        int attemptNumber = (int) completedOrExistingAttempts + 1;

        int totalMarks = quiz.getQuestions() != null
                ? quiz.getQuestions().stream().mapToInt(Question::getMarks).sum()
                : 0;

        QuizAttempt newAttempt = QuizAttempt.builder()
                .user(student)
                .quiz(quiz)
                .attemptNumber(attemptNumber)
                .status(AttemptStatus.IN_PROGRESS)
                .startedAt(now)
                .expiresAt(expiresAt)
                .totalMarks(totalMarks)
                .answers(new ArrayList<>())
                .build();

        QuizAttempt savedAttempt = quizAttemptRepository.save(newAttempt);

        long remainingSeconds = Math.max(0, Duration.between(now, expiresAt).getSeconds());
        List<StudentQuestionResponse> sanitizedQuestions = mapQuestionsToSanitized(quiz.getQuestions());

        return QuizStartResponse.builder()
                .attemptId(savedAttempt.getId())
                .quizId(quiz.getId())
                .quizTitle(quiz.getTitle())
                .attemptNumber(savedAttempt.getAttemptNumber())
                .durationMinutes(quiz.getDuration())
                .startedAt(savedAttempt.getStartedAt())
                .expiresAt(savedAttempt.getExpiresAt())
                .remainingTimeSeconds(remainingSeconds)
                .questions(sanitizedQuestions)
                .build();
    }

    @Override
    @Transactional
    public AttemptDetailResponse getAttemptById(String studentEmail, Long attemptId) {
        User student = userRepository.findByEmailIgnoreCase(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", studentEmail));

        QuizAttempt attempt = quizAttemptRepository.findByIdAndUserId(attemptId, student.getId())
                .orElseThrow(() -> new ResourceNotFoundException("QuizAttempt", "id", attemptId));

        LocalDateTime now = LocalDateTime.now();

        // Check if in-progress attempt has expired
        if (attempt.getStatus() == AttemptStatus.IN_PROGRESS && now.isAfter(attempt.getExpiresAt())) {
            attempt.setStatus(AttemptStatus.TIME_EXPIRED);
            attempt.setCompletedAt(attempt.getExpiresAt());
            attempt = quizAttemptRepository.save(attempt);
        }

        long remainingSeconds = attempt.getStatus() == AttemptStatus.IN_PROGRESS
                ? Math.max(0, Duration.between(now, attempt.getExpiresAt()).getSeconds())
                : 0L;

        List<StudentQuestionResponse> sanitizedQuestions = attempt.getQuiz() != null
                ? mapQuestionsToSanitized(attempt.getQuiz().getQuestions())
                : List.of();

        return AttemptDetailResponse.builder()
                .attemptId(attempt.getId())
                .quizId(attempt.getQuiz() != null ? attempt.getQuiz().getId() : null)
                .quizTitle(attempt.getQuiz() != null ? attempt.getQuiz().getTitle() : null)
                .attemptNumber(attempt.getAttemptNumber())
                .status(attempt.getStatus())
                .startedAt(attempt.getStartedAt())
                .expiresAt(attempt.getExpiresAt())
                .remainingTimeSeconds(remainingSeconds)
                .score(attempt.getScore())
                .totalMarks(attempt.getTotalMarks())
                .percentage(attempt.getPercentage())
                .correctAnswers(attempt.getCorrectAnswers())
                .incorrectAnswers(attempt.getIncorrectAnswers())
                .unanswered(attempt.getUnanswered())
                .passed(attempt.getPassed())
                .timeTakenSeconds(attempt.getTimeTakenSeconds())
                .completedAt(attempt.getCompletedAt())
                .questions(sanitizedQuestions)
                .build();
    }

    @Override
    @Transactional
    public List<StudentAttemptSummaryResponse> getStudentAttempts(String studentEmail) {
        User student = userRepository.findByEmailIgnoreCase(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", studentEmail));

        List<QuizAttempt> attempts = quizAttemptRepository.findByUserIdOrderByStartedAtDesc(student.getId());
        LocalDateTime now = LocalDateTime.now();

        return attempts.stream().map(attempt -> {
            if (attempt.getStatus() == AttemptStatus.IN_PROGRESS && now.isAfter(attempt.getExpiresAt())) {
                attempt.setStatus(AttemptStatus.TIME_EXPIRED);
                attempt.setCompletedAt(attempt.getExpiresAt());
                quizAttemptRepository.save(attempt);
            }

            return StudentAttemptSummaryResponse.builder()
                    .attemptId(attempt.getId())
                    .quizId(attempt.getQuiz() != null ? attempt.getQuiz().getId() : null)
                    .quizTitle(attempt.getQuiz() != null ? attempt.getQuiz().getTitle() : null)
                    .attemptNumber(attempt.getAttemptNumber())
                    .status(attempt.getStatus())
                    .score(attempt.getScore())
                    .totalMarks(attempt.getTotalMarks())
                    .percentage(attempt.getPercentage())
                    .passed(attempt.getPassed())
                    .timeTakenSeconds(attempt.getTimeTakenSeconds())
                    .startedAt(attempt.getStartedAt())
                    .completedAt(attempt.getCompletedAt())
                    .build();
        }).toList();
    }

    @Override
    @Transactional
    public QuizResultResponse submitQuiz(String studentEmail, Long attemptId, QuizSubmitRequest request) {
        User student = userRepository.findByEmailIgnoreCase(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", studentEmail));

        QuizAttempt attempt = quizAttemptRepository.findByIdAndUserId(attemptId, student.getId())
                .orElseThrow(() -> new ResourceNotFoundException("QuizAttempt", "id", attemptId));

        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            throw new BadRequestException("Attempt with ID " + attemptId + " is already " + attempt.getStatus().name() + " and cannot be submitted again.");
        }

        LocalDateTime now = LocalDateTime.now();
        AttemptStatus finalStatus = now.isAfter(attempt.getExpiresAt())
                ? AttemptStatus.TIME_EXPIRED
                : AttemptStatus.COMPLETED;

        LocalDateTime completedAt = now.isAfter(attempt.getExpiresAt()) ? attempt.getExpiresAt() : now;

        Quiz quiz = attempt.getQuiz();
        List<Question> questions = quiz.getQuestions() != null ? quiz.getQuestions() : List.of();

        // Map submitted answers
        Map<Long, Long> submissionMap = new HashMap<>();
        if (request != null && request.getAnswers() != null) {
            for (QuestionAnswerRequest ans : request.getAnswers()) {
                if (ans.getQuestionId() != null) {
                    submissionMap.put(ans.getQuestionId(), ans.getSelectedOptionId());
                }
            }
        }

        int obtainedMarks = 0;
        int totalAvailableMarks = 0;
        int correctCount = 0;
        int incorrectCount = 0;
        int unansweredCount = 0;

        List<QuizAnswer> answersToSave = new ArrayList<>();
        List<QuestionResultResponse> questionResults = new ArrayList<>();

        for (Question question : questions) {
            int qMarks = question.getMarks() != null ? question.getMarks() : 1;
            totalAvailableMarks += qMarks;

            Option correctOption = question.getOptions() != null
                    ? question.getOptions().stream()
                    .filter(opt -> Boolean.TRUE.equals(opt.getIsCorrect()))
                    .findFirst()
                    .orElse(null)
                    : null;

            Long selectedOptId = submissionMap.get(question.getId());

            if (selectedOptId == null) {
                unansweredCount++;
                QuizAnswer answer = QuizAnswer.builder()
                        .attempt(attempt)
                        .question(question)
                        .selectedOption(null)
                        .isCorrect(false)
                        .marksObtained(0)
                        .build();
                answersToSave.add(answer);

                questionResults.add(QuestionResultResponse.builder()
                        .questionId(question.getId())
                        .questionText(question.getQuestionText())
                        .marks(qMarks)
                        .marksObtained(0)
                        .isCorrect(false)
                        .selectedOptionId(null)
                        .selectedOptionText(null)
                        .correctOptionId(correctOption != null ? correctOption.getId() : null)
                        .correctOptionText(correctOption != null ? correctOption.getOptionText() : null)
                        .explanation(question.getExplanation())
                        .build());
            } else {
                Option selectedOption = question.getOptions() != null
                        ? question.getOptions().stream()
                        .filter(o -> o.getId().equals(selectedOptId))
                        .findFirst()
                        .orElse(null)
                        : null;

                boolean isCorrect = selectedOption != null && Boolean.TRUE.equals(selectedOption.getIsCorrect());
                int marksForQuestion = isCorrect ? qMarks : 0;

                if (isCorrect) {
                    correctCount++;
                    obtainedMarks += qMarks;
                } else {
                    incorrectCount++;
                }

                QuizAnswer answer = QuizAnswer.builder()
                        .attempt(attempt)
                        .question(question)
                        .selectedOption(selectedOption)
                        .isCorrect(isCorrect)
                        .marksObtained(marksForQuestion)
                        .build();
                answersToSave.add(answer);

                questionResults.add(QuestionResultResponse.builder()
                        .questionId(question.getId())
                        .questionText(question.getQuestionText())
                        .marks(qMarks)
                        .marksObtained(marksForQuestion)
                        .isCorrect(isCorrect)
                        .selectedOptionId(selectedOptId)
                        .selectedOptionText(selectedOption != null ? selectedOption.getOptionText() : "Unknown Option")
                        .correctOptionId(correctOption != null ? correctOption.getId() : null)
                        .correctOptionText(correctOption != null ? correctOption.getOptionText() : null)
                        .explanation(question.getExplanation())
                        .build());
            }
        }

        double percentage = totalAvailableMarks > 0
                ? Math.round(((double) obtainedMarks / totalAvailableMarks * 100.0) * 100.0) / 100.0
                : 0.0;

        boolean passed = percentage >= quiz.getPassingPercentage();
        int timeTakenSeconds = Math.max(0, (int) Duration.between(attempt.getStartedAt(), completedAt).getSeconds());

        attempt.setScore(obtainedMarks);
        attempt.setTotalMarks(totalAvailableMarks);
        attempt.setPercentage(percentage);
        attempt.setCorrectAnswers(correctCount);
        attempt.setIncorrectAnswers(incorrectCount);
        attempt.setUnanswered(unansweredCount);
        attempt.setPassed(passed);
        attempt.setStatus(finalStatus);
        attempt.setTimeTakenSeconds(timeTakenSeconds);
        attempt.setCompletedAt(completedAt);

        attempt.getAnswers().clear();
        attempt.getAnswers().addAll(answersToSave);

        QuizAttempt savedAttempt = quizAttemptRepository.save(attempt);

        return QuizResultResponse.builder()
                .attemptId(savedAttempt.getId())
                .quizId(quiz.getId())
                .quizTitle(quiz.getTitle())
                .attemptNumber(savedAttempt.getAttemptNumber())
                .status(savedAttempt.getStatus())
                .score(savedAttempt.getScore())
                .totalMarks(savedAttempt.getTotalMarks())
                .percentage(savedAttempt.getPercentage())
                .passingPercentage(quiz.getPassingPercentage())
                .passed(savedAttempt.getPassed())
                .correctAnswers(savedAttempt.getCorrectAnswers())
                .incorrectAnswers(savedAttempt.getIncorrectAnswers())
                .unanswered(savedAttempt.getUnanswered())
                .timeTakenSeconds(savedAttempt.getTimeTakenSeconds())
                .startedAt(savedAttempt.getStartedAt())
                .completedAt(savedAttempt.getCompletedAt())
                .questionResults(questionResults)
                .build();
    }

    private List<StudentQuestionResponse> mapQuestionsToSanitized(List<Question> questions) {
        if (questions == null) {
            return List.of();
        }

        return questions.stream().map(q -> StudentQuestionResponse.builder()
                .id(q.getId())
                .questionText(q.getQuestionText())
                .marks(q.getMarks())
                .difficulty(q.getDifficulty())
                .questionType(q.getQuestionType())
                .options(q.getOptions() != null
                        ? q.getOptions().stream().map(opt -> StudentOptionResponse.builder()
                        .id(opt.getId())
                        .optionText(opt.getOptionText())
                        .build()).toList()
                        : List.of())
                .build()).toList();
    }
}
