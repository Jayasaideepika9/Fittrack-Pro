package com.fittrackpro.progress.dto;

import java.time.LocalDate;

public class WeeklyActivitySummaryResponse {

    private LocalDate date;
    private Integer totalStepGoal;
    private Boolean stepGoalCompleted;
    private Double totalCaloriesBurned;

    public WeeklyActivitySummaryResponse() {
        // Required by framework serialization or persistence.
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Integer getTotalStepGoal() {
        return totalStepGoal;
    }

    public void setTotalStepGoal(Integer totalStepGoal) {
        this.totalStepGoal = totalStepGoal;
    }

    public Boolean getStepGoalCompleted() {
        return stepGoalCompleted;
    }

    public void setStepGoalCompleted(Boolean stepGoalCompleted) {
        this.stepGoalCompleted = stepGoalCompleted;
    }

    public Double getTotalCaloriesBurned() {
        return totalCaloriesBurned;
    }

    public void setTotalCaloriesBurned(Double totalCaloriesBurned) {
        this.totalCaloriesBurned = totalCaloriesBurned;
    }
}
