package com.fittrackpro.activity.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class ActivityRequest {

    @NotNull
    private Long userId;

    @Min(1)
    private Integer stepGoal;

    private Boolean stepGoalCompleted;

    @NotNull
    private Double caloriesBurned;

    private LocalDate date;

    public ActivityRequest() {
        // Required by framework serialization or persistence.
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Integer getStepGoal() {
        return stepGoal;
    }

    public void setStepGoal(Integer stepGoal) {
        this.stepGoal = stepGoal;
    }

    public Boolean getStepGoalCompleted() {
        return stepGoalCompleted;
    }

    public void setStepGoalCompleted(Boolean stepGoalCompleted) {
        this.stepGoalCompleted = stepGoalCompleted;
    }

    public Double getCaloriesBurned() {
        return caloriesBurned;
    }

    public void setCaloriesBurned(Double caloriesBurned) {
        this.caloriesBurned = caloriesBurned;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }
}
