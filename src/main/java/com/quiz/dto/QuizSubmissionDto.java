package com.quiz.dto;

import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

public class QuizSubmissionDto {

    @NotNull(message = "Category ID is required")
    private Long categoryId;

    private List<AnswerSubmissionDto> answers = new ArrayList<>();

    public QuizSubmissionDto() {
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public List<AnswerSubmissionDto> getAnswers() {
        return answers;
    }

    public void setAnswers(List<AnswerSubmissionDto> answers) {
        this.answers = answers;
    }
}
