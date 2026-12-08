package com.quiz.service;

import com.quiz.dto.AdminStatsDto;
import com.quiz.dto.UserSummaryDto;
import com.quiz.repository.CategoryRepository;
import com.quiz.repository.QuestionRepository;
import com.quiz.repository.QuizAttemptRepository;
import com.quiz.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final QuestionRepository questionRepository;
    private final QuizAttemptRepository quizAttemptRepository;

    public AdminService(UserRepository userRepository,
                        CategoryRepository categoryRepository,
                        QuestionRepository questionRepository,
                        QuizAttemptRepository quizAttemptRepository) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.questionRepository = questionRepository;
        this.quizAttemptRepository = quizAttemptRepository;
    }

    @Transactional(readOnly = true)
    public AdminStatsDto getDashboardStats() {
        long users = userRepository.countByRole("ROLE_USER");
        long categories = categoryRepository.count();
        long questions = questionRepository.count();
        long attempts = quizAttemptRepository.count();
        return new AdminStatsDto(users, categories, questions, attempts);
    }

    @Transactional(readOnly = true)
    public List<UserSummaryDto> getAllUsers() {
        return userRepository.findAllByOrderByIdDesc().stream()
                .map(user -> new UserSummaryDto(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getRole(),
                        quizAttemptRepository.countByUserId(user.getId())
                ))
                .toList();
    }
}
