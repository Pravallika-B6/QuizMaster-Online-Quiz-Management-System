package com.quiz.service;

import com.quiz.dto.RegisterRequest;
import com.quiz.dto.UserSummaryDto;
import com.quiz.entity.User;
import com.quiz.exception.BadRequestException;
import com.quiz.exception.ResourceNotFoundException;
import com.quiz.repository.QuizAttemptRepository;
import com.quiz.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,
                       QuizAttemptRepository quizAttemptRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.quizAttemptRepository = quizAttemptRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserSummaryDto registerUser(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BadRequestException("An account with this email already exists.");
        }

        User user = new User();
        user.setName(request.getName().trim());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("ROLE_USER");

        User saved = userRepository.save(user);
        return new UserSummaryDto(saved.getId(), saved.getName(), saved.getEmail(), saved.getRole(), 0L);
    }

    @Transactional(readOnly = true)
    public UserSummaryDto getCurrentUserProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        long attempts = quizAttemptRepository.countByUserId(user.getId());
        return new UserSummaryDto(user.getId(), user.getName(), user.getEmail(), user.getRole(), attempts);
    }
}
