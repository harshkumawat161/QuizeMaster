package com.dailycodework.QuizeMaster.repository;

import com.dailycodework.QuizeMaster.entity.Difficulty;
import com.dailycodework.QuizeMaster.entity.Quiz;
import com.dailycodework.QuizeMaster.entity.QuizStatus;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class StudentQuizSpecification {

    public static Specification<Quiz> filterPublishedQuizzes(
            Long categoryId,
            Difficulty difficulty,
            Integer maxDuration,
            String search) {

        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 1. Mandatory rule: Quiz must be PUBLISHED
            predicates.add(criteriaBuilder.equal(root.get("status"), QuizStatus.PUBLISHED));

            // 2. Optional Category filter
            if (categoryId != null) {
                predicates.add(criteriaBuilder.equal(root.get("category").get("id"), categoryId));
            }

            // 3. Optional Difficulty filter
            if (difficulty != null) {
                predicates.add(criteriaBuilder.equal(root.get("difficulty"), difficulty));
            }

            // 4. Optional Max Duration filter
            if (maxDuration != null && maxDuration > 0) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("duration"), maxDuration));
            }

            // 5. Optional Search keyword across title, description, and category name
            if (search != null && !search.trim().isEmpty()) {
                String searchPattern = "%" + search.trim().toLowerCase() + "%";
                Predicate titleMatch = criteriaBuilder.like(criteriaBuilder.lower(root.get("title")), searchPattern);
                Predicate descMatch = criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), searchPattern);
                Predicate catMatch = criteriaBuilder.like(criteriaBuilder.lower(root.join("category", JoinType.LEFT).get("name")), searchPattern);
                predicates.add(criteriaBuilder.or(titleMatch, descMatch, catMatch));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
