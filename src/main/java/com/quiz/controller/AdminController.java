package com.quiz.controller;

import com.quiz.dto.AdminStatsDto;
import com.quiz.dto.QuizResultDto;
import com.quiz.dto.UserSummaryDto;
import com.quiz.service.AdminService;
import com.quiz.service.QuizService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final QuizService quizService;

    public AdminController(AdminService adminService, QuizService quizService) {
        this.adminService = adminService;
        this.quizService = quizService;
    }

    @GetMapping("/stats")
    public ResponseEntity<AdminStatsDto> getStats() {
        return ResponseEntity.ok(adminService.getDashboardStats());
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserSummaryDto>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @GetMapping("/results")
    public ResponseEntity<List<QuizResultDto>> getAllResults() {
        return ResponseEntity.ok(quizService.getAllAttempts());
    }
}
