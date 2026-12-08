package com.quiz.dto;

public class UserSummaryDto {

    private Long id;
    private String name;
    private String email;
    private String role;
    private long totalAttempts;

    public UserSummaryDto() {
    }

    public UserSummaryDto(Long id, String name, String email, String role, long totalAttempts) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.totalAttempts = totalAttempts;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public long getTotalAttempts() {
        return totalAttempts;
    }

    public void setTotalAttempts(long totalAttempts) {
        this.totalAttempts = totalAttempts;
    }
}
