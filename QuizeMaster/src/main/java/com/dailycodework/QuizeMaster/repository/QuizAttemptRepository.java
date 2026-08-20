package com.dailycodework.QuizeMaster.repository;

import com.dailycodework.QuizeMaster.entity.AttemptStatus;
import com.dailycodework.QuizeMaster.entity.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {

    long countByUserIdAndQuizId(Long userId, Long quizId);

    Optional<QuizAttempt> findFirstByUserIdAndQuizIdAndStatus(Long userId, Long quizId, AttemptStatus status);

    List<QuizAttempt> findByUserIdOrderByStartedAtDesc(Long userId);

    List<QuizAttempt> findByQuizIdOrderByStartedAtDesc(Long quizId);

    Optional<QuizAttempt> findByIdAndUserId(Long id, Long userId);

    long countByPassed(Boolean passed);

    long countByStatusIn(Collection<AttemptStatus> statuses);

    long countByPassedAndStatusIn(Boolean passed, Collection<AttemptStatus> statuses);

    @Query("SELECT AVG(a.percentage) FROM QuizAttempt a WHERE a.status IN :statuses")
    Double findAveragePercentageByStatusIn(@Param("statuses") Collection<AttemptStatus> statuses);

    @Query("SELECT a FROM QuizAttempt a JOIN FETCH a.user u JOIN FETCH a.quiz q WHERE a.status IN :statuses")
    List<QuizAttempt> findCompletedAttempts(@Param("statuses") Collection<AttemptStatus> statuses);

    @Query("SELECT a FROM QuizAttempt a JOIN FETCH a.user u JOIN FETCH a.quiz q WHERE a.status IN :statuses AND a.startedAt >= :startDate")
    List<QuizAttempt> findCompletedAttemptsSince(
            @Param("statuses") Collection<AttemptStatus> statuses,
            @Param("startDate") LocalDateTime startDate
    );

    @Query("SELECT a FROM QuizAttempt a JOIN FETCH a.user u JOIN FETCH a.quiz q WHERE a.status IN :statuses AND q.category.id = :categoryId")
    List<QuizAttempt> findCompletedAttemptsByCategory(
            @Param("statuses") Collection<AttemptStatus> statuses,
            @Param("categoryId") Long categoryId
    );

    @Query("SELECT a FROM QuizAttempt a JOIN FETCH a.user u JOIN FETCH a.quiz q WHERE a.status IN :statuses AND a.startedAt >= :startDate AND q.category.id = :categoryId")
    List<QuizAttempt> findCompletedAttemptsSinceAndCategory(
            @Param("statuses") Collection<AttemptStatus> statuses,
            @Param("startDate") LocalDateTime startDate,
            @Param("categoryId") Long categoryId
    );

    @Query("SELECT a.quiz.id, a.quiz.title, a.quiz.category.name, COUNT(a.id), AVG(a.percentage) " +
           "FROM QuizAttempt a GROUP BY a.quiz.id, a.quiz.title, a.quiz.category.name ORDER BY COUNT(a.id) DESC")
    List<Object[]> findMostPopularQuizzes();

    @Query("SELECT a.quiz.category.id, a.quiz.category.name, COUNT(DISTINCT a.quiz.id), COUNT(a.id) " +
           "FROM QuizAttempt a GROUP BY a.quiz.category.id, a.quiz.category.name ORDER BY COUNT(a.id) DESC")
    List<Object[]> findMostPopularCategories();
}
