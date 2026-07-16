package com.fittrackpro.progress.dto;

import java.time.LocalDate;

public class WeeklyProgressItem {

    private LocalDate date;
    private Double caloriesConsumed;
    private Double proteinConsumed;
    private Double caloriesBurned;
    private Long workoutsCompleted;

    public WeeklyProgressItem() {
        // Required by framework serialization or persistence.
    }

    public WeeklyProgressItem(LocalDate date, Double caloriesConsumed, Double proteinConsumed,
                              Double caloriesBurned, Long workoutsCompleted) {
        this.date = date;
        this.caloriesConsumed = caloriesConsumed;
        this.proteinConsumed = proteinConsumed;
        this.caloriesBurned = caloriesBurned;
        this.workoutsCompleted = workoutsCompleted;
    }

    public LocalDate getDate() {
        return date;
    }

    public Double getCaloriesConsumed() {
        return caloriesConsumed;
    }

    public Double getProteinConsumed() {
        return proteinConsumed;
    }

    public Double getCaloriesBurned() {
        return caloriesBurned;
    }

    public Long getWorkoutsCompleted() {
        return workoutsCompleted;
    }
}
