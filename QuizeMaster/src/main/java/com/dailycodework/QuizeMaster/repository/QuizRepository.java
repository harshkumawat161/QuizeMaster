package com.dailycodework.QuizeMaster.repository;

import com.dailycodework.QuizeMaster.entity.Difficulty;
import com.dailycodework.QuizeMaster.entity.Quiz;
import com.dailycodework.QuizeMaster.entity.QuizStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuizRepository extends JpaRepository<Quiz, Long>, JpaSpecificationExecutor<Quiz> {

    List<Quiz> findByCategoryId(Long categoryId);

    List<Quiz> findByStatus(QuizStatus status);

    List<Quiz> findByCategoryIdAndStatus(Long categoryId, QuizStatus status);

    List<Quiz> findByDifficulty(Difficulty difficulty);

    Page<Quiz> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    boolean existsByTitleIgnoreCase(String title);

    boolean existsByTitleIgnoreCaseAndIdNot(String title, Long id);

    long countByStatus(QuizStatus status);
}
