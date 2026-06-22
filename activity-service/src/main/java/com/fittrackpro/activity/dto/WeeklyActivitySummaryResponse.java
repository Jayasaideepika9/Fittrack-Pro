package com.fittrackpro.activity.dto;

import java.time.LocalDate;

public class WeeklyActivitySummaryResponse {

    private LocalDate date;
    private Integer totalStepGoal;
    private Boolean stepGoalCompleted;
    private Double totalCaloriesBurned;

    public WeeklyActivitySummaryResponse(LocalDate date, Integer totalStepGoal, Boolean stepGoalCompleted, Double totalCaloriesBurned) {
        this.date = date;
        this.totalStepGoal = totalStepGoal;
        this.stepGoalCompleted = stepGoalCompleted;
        this.totalCaloriesBurned = totalCaloriesBurned;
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
