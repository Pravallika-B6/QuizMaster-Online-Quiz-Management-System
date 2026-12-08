package com.quiz.controller;

import com.quiz.dto.QuestionDto;
import com.quiz.dto.QuestionPublicDto;
import com.quiz.service.QuestionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @GetMapping("/api/admin/questions")
    public ResponseEntity<List<QuestionDto>> getAllQuestions(
            @RequestParam(required = false) Long categoryId) {
        return ResponseEntity.ok(questionService.getAllQuestions(categoryId));
    }

    @GetMapping("/api/admin/questions/{id}")
    public ResponseEntity<QuestionDto> getQuestion(@PathVariable Long id) {
        return ResponseEntity.ok(questionService.getQuestionById(id));
    }

    @PostMapping("/api/admin/questions")
    public ResponseEntity<QuestionDto> createQuestion(@Valid @RequestBody QuestionDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(questionService.createQuestion(dto));
    }

    @PutMapping("/api/admin/questions/{id}")
    public ResponseEntity<QuestionDto> updateQuestion(@PathVariable Long id,
                                                      @Valid @RequestBody QuestionDto dto) {
        return ResponseEntity.ok(questionService.updateQuestion(id, dto));
    }

    @DeleteMapping("/api/admin/questions/{id}")
    public ResponseEntity<Map<String, String>> deleteQuestion(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        return ResponseEntity.ok(Map.of("message", "Question deleted successfully."));
    }

    @GetMapping("/api/quiz/{categoryId}/questions")
    public ResponseEntity<List<QuestionPublicDto>> getQuizQuestions(@PathVariable Long categoryId) {
        return ResponseEntity.ok(questionService.getQuizQuestionsByCategory(categoryId));
    }
}
