package com.quiz.controller;

import com.quiz.dto.QuizResultDto;
import com.quiz.dto.QuizSubmissionDto;
import com.quiz.service.QuizService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quiz")
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @PostMapping("/submit")
    public ResponseEntity<QuizResultDto> submitQuiz(@Valid @RequestBody QuizSubmissionDto submission,
                                                    Authentication authentication) {
        QuizResultDto result = quizService.submitQuiz(authentication.getName(), submission);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @GetMapping("/attempts")
    public ResponseEntity<List<QuizResultDto>> getMyAttempts(Authentication authentication) {
        return ResponseEntity.ok(quizService.getUserAttempts(authentication.getName()));
    }

    @GetMapping("/attempts/{attemptId}")
    public ResponseEntity<QuizResultDto> getAttemptDetails(@PathVariable Long attemptId,
                                                           Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
        return ResponseEntity.ok(quizService.getAttemptResult(attemptId, authentication.getName(), isAdmin));
    }
}
