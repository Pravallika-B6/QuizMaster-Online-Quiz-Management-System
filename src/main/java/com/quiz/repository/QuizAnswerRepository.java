package com.quiz.repository;

import com.quiz.entity.QuizAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizAnswerRepository extends JpaRepository<QuizAnswer, Long> {

    void deleteByQuestionId(Long questionId);
}
