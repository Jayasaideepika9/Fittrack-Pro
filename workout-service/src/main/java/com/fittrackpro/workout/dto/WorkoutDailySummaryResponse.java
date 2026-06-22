package com.fittrackpro.workout.dto;

import java.time.LocalDate;

public class WorkoutDailySummaryResponse {

    private LocalDate date;
    private long completedCount;
    private double totalCaloriesBurned;

    public WorkoutDailySummaryResponse(LocalDate date, long completedCount, double totalCaloriesBurned) {
        this.date = date;
        this.completedCount = completedCount;
        this.totalCaloriesBurned = totalCaloriesBurned;
    }

    public LocalDate getDate() {
        return date;
    }

    public long getCompletedCount() {
        return completedCount;
    }

    public double getTotalCaloriesBurned() {
        return totalCaloriesBurned;
    }
}
