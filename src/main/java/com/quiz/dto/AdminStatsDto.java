package com.quiz.dto;

public class AdminStatsDto {

    private long totalUsers;
    private long totalCategories;
    private long totalQuestions;
    private long totalAttempts;

    public AdminStatsDto() {
    }

    public AdminStatsDto(long totalUsers, long totalCategories, long totalQuestions, long totalAttempts) {
        this.totalUsers = totalUsers;
        this.totalCategories = totalCategories;
        this.totalQuestions = totalQuestions;
        this.totalAttempts = totalAttempts;
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public long getTotalCategories() {
        return totalCategories;
    }

    public void setTotalCategories(long totalCategories) {
        this.totalCategories = totalCategories;
    }

    public long getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(long totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public long getTotalAttempts() {
        return totalAttempts;
    }

    public void setTotalAttempts(long totalAttempts) {
        this.totalAttempts = totalAttempts;
    }
}
