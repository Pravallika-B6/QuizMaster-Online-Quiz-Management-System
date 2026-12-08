package com.quiz.repository;

import com.quiz.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findByCategoryIdOrderByIdAsc(Long categoryId);

    List<Question> findAllByOrderByIdDesc();

    long countByCategoryId(Long categoryId);
}
