package com.fittrackpro.progress.dto;

import java.time.LocalDate;

public class DailyAnalyticsResponse {

    private Long userId;
    private LocalDate date;
    private Double totalCaloriesConsumed;
    private Double totalProteinConsumed;
    private Integer totalStepGoal;
    private Boolean stepGoalCompleted;
    private Double totalCaloriesBurned;
    private Long workoutsCompleted;
    private Double bmi;
    private String bmiCategory;

    public DailyAnalyticsResponse() {
        // Required by framework serialization or persistence.
    }

    @SuppressWarnings("java:S107")
    public DailyAnalyticsResponse(Long userId, LocalDate date, Double totalCaloriesConsumed, Double totalProteinConsumed,
                                  Integer totalStepGoal, Boolean stepGoalCompleted,
                                  Double totalCaloriesBurned, Long workoutsCompleted,
                                  Double bmi, String bmiCategory) {
        this.userId = userId;
        this.date = date;
        this.totalCaloriesConsumed = totalCaloriesConsumed;
        this.totalProteinConsumed = totalProteinConsumed;
        this.totalStepGoal = totalStepGoal;
        this.stepGoalCompleted = stepGoalCompleted;
        this.totalCaloriesBurned = totalCaloriesBurned;
        this.workoutsCompleted = workoutsCompleted;
        this.bmi = bmi;
        this.bmiCategory = bmiCategory;
    }

    public Long getUserId() {
        return userId;
    }

    public LocalDate getDate() {
        return date;
    }

    public Double getTotalCaloriesConsumed() {
        return totalCaloriesConsumed;
    }

    public Double getTotalProteinConsumed() {
        return totalProteinConsumed;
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

    public Long getWorkoutsCompleted() {
        return workoutsCompleted;
    }

    public Double getBmi() {
        return bmi;
    }

    public String getBmiCategory() {
        return bmiCategory;
    }
}
