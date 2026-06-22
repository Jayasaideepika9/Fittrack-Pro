package com.fittrackpro.activity.dto;

import java.time.LocalDate;

public class ActivityResponse {

    private Long id;
    private Long userId;
    private Integer stepGoal;
    private Boolean stepGoalCompleted;
    private Double caloriesBurned;
    private LocalDate date;

    public ActivityResponse() {
        // Required by framework serialization or persistence.
    }

    public ActivityResponse(Long id, Long userId, Integer stepGoal, Boolean stepGoalCompleted, Double caloriesBurned, LocalDate date) {
        this.id = id;
        this.userId = userId;
        this.stepGoal = stepGoal;
        this.stepGoalCompleted = stepGoalCompleted;
        this.caloriesBurned = caloriesBurned;
        this.date = date;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public Integer getStepGoal() {
        return stepGoal;
    }

    public Boolean getStepGoalCompleted() {
        return stepGoalCompleted;
    }

    public Double getCaloriesBurned() {
        return caloriesBurned;
    }

    public LocalDate getDate() {
        return date;
    }
}
