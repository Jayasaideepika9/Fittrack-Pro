package com.fittrackpro.diet.dto;

import java.time.LocalDate;

public class DietPlanCompletionResponse {

    private Long id;
    private Long userId;
    private Long dietPlanId;
    private Boolean completed;
    private LocalDate date;

    public DietPlanCompletionResponse() {
        // Required by framework serialization.
    }

    public DietPlanCompletionResponse(Long id, Long userId, Long dietPlanId, Boolean completed, LocalDate date) {
        this.id = id;
        this.userId = userId;
        this.dietPlanId = dietPlanId;
        this.completed = completed;
        this.date = date;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getDietPlanId() {
        return dietPlanId;
    }

    public Boolean getCompleted() {
        return completed;
    }

    public LocalDate getDate() {
        return date;
    }
}
