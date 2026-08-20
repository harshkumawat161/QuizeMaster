package com.dailycodework.QuizeMaster.repository;

import com.dailycodework.QuizeMaster.entity.Difficulty;
import com.dailycodework.QuizeMaster.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findByQuizId(Long quizId);

    List<Question> findByQuizIdAndDifficulty(Long quizId, Difficulty difficulty);

    long countByQuizId(Long quizId);
}
