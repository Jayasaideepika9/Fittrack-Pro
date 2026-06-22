package com.fittrackpro.diet.dto;

import java.time.LocalDate;

public class DietPlanCompletionRequest {

    private Long userId;
    private Long dietPlanId;
    private Boolean completed;
    private LocalDate date;

    public DietPlanCompletionRequest() {
        // Required by framework serialization.
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getDietPlanId() {
        return dietPlanId;
    }

    public void setDietPlanId(Long dietPlanId) {
        this.dietPlanId = dietPlanId;
    }

    public Boolean getCompleted() {
        return completed;
    }

    public void setCompleted(Boolean completed) {
        this.completed = completed;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }
}
