package com.fittrackpro.diet.dto;

import java.time.LocalDate;

public class WeeklyCaloriesResponse {

    private LocalDate date;
    private Double totalCalories;
    private Double totalProtein;

    public WeeklyCaloriesResponse(LocalDate date, Double totalCalories, Double totalProtein) {
        this.date = date;
        this.totalCalories = totalCalories;
        this.totalProtein = totalProtein;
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
