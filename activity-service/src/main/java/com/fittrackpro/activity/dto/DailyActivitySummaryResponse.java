package com.fittrackpro.activity.dto;

import java.time.LocalDate;

public class DailyActivitySummaryResponse {

    private Long userId;
    private LocalDate date;
    private Integer totalStepGoal;
    private Boolean stepGoalCompleted;
    private Double totalCaloriesBurned;

    public DailyActivitySummaryResponse(Long userId, LocalDate date, Integer totalStepGoal,
                                        Boolean stepGoalCompleted, Double totalCaloriesBurned) {
        this.userId = userId;
        this.date = date;
        this.totalStepGoal = totalStepGoal;
        this.stepGoalCompleted = stepGoalCompleted;
        this.totalCaloriesBurned = totalCaloriesBurned;
    }

    public Long getUserId() {
        return userId;
    }

    public LocalDate getDate() {
        return date;
    }

    public Integer getTotalStepGoal() {
        return totalStepGoal;
    }

    public Boolean getStepGoalCompleted() {
        return stepGoalCompleted;
    }

    public Double getTotalCaloriesBurned() {
        return totalCaloriesBurned;
    }
}
