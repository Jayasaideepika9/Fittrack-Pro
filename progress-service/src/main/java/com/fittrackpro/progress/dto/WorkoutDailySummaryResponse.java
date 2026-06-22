package com.fittrackpro.progress.dto;

import java.time.LocalDate;

public class WorkoutDailySummaryResponse {

    private LocalDate date;
    private Long completedCount;
    private Double totalCaloriesBurned;

    public WorkoutDailySummaryResponse() {
        // Required by framework serialization or persistence.
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Long getCompletedCount() {
        return completedCount;
    }

    public void setCompletedCount(Long completedCount) {
        this.completedCount = completedCount;
    }

    public Double getTotalCaloriesBurned() {
        return totalCaloriesBurned;
    }

    public void setTotalCaloriesBurned(Double totalCaloriesBurned) {
        this.totalCaloriesBurned = totalCaloriesBurned;
    }
}
