package com.fittrackpro.diet.dto;

import java.time.LocalDate;

public class DailyCaloriesResponse {

    private Long userId;
    private LocalDate date;
    private Double totalCalories;
    private Double totalProtein;

    public DailyCaloriesResponse(Long userId, LocalDate date, Double totalCalories, Double totalProtein) {
        this.userId = userId;
        this.date = date;
        this.totalCalories = totalCalories;
        this.totalProtein = totalProtein;
    }

    public Long getUserId() {
        return userId;
    }

    public LocalDate getDate() {
        return date;
    }

    public Double getTotalCalories() {
        return totalCalories;
    }

    public Double getTotalProtein() {
        return totalProtein;
    }
}
