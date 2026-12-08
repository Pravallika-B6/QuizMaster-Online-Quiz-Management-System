package com.quiz.repository;

import com.quiz.entity.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {

    List<QuizAttempt> findByUserIdOrderByAttemptedAtDesc(Long userId);

    List<QuizAttempt> findAllByOrderByAttemptedAtDesc();

    long countByUserId(Long userId);

    long countByCategoryId(Long categoryId);
}
