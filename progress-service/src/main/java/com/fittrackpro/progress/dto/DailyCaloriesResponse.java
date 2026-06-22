package com.fittrackpro.progress.dto;

import java.time.LocalDate;

public class DailyCaloriesResponse {

    private Long userId;
    private LocalDate date;
    private Double totalCalories;
    private Double totalProtein;

    public DailyCaloriesResponse() {
        // Required by framework serialization or persistence.
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Double getTotalCalories() {
        return totalCalories;
    }

    public void setTotalCalories(Double totalCalories) {
        this.totalCalories = totalCalories;
    }

    public Double getTotalProtein() {
        return totalProtein;
    }

    public void setTotalProtein(Double totalProtein) {
        this.totalProtein = totalProtein;
    }
}
