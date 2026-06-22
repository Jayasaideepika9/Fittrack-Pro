package com.fittrackpro.diet.dto;

import java.time.LocalDate;

public class DietLogResponse {

    private Long id;
    private Long userId;
    private String foodName;
    private Double quantity;
    private Double caloriesPerUnit;
    private Double totalCalories;
    private Double proteinPerUnit;
    private Double totalProtein;
    private LocalDate date;

    public DietLogResponse() {
        // Required by framework serialization or persistence.
    }

    @SuppressWarnings("java:S107")
    public DietLogResponse(Long id, Long userId, String foodName, Double quantity, Double caloriesPerUnit,
                           Double totalCalories, Double proteinPerUnit, Double totalProtein, LocalDate date) {
        this.id = id;
        this.userId = userId;
        this.foodName = foodName;
        this.quantity = quantity;
        this.caloriesPerUnit = caloriesPerUnit;
        this.totalCalories = totalCalories;
        this.proteinPerUnit = proteinPerUnit;
        this.totalProtein = totalProtein;
        this.date = date;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getFoodName() {
        return foodName;
    }

    public Double getQuantity() {
        return quantity;
    }

    public Double getCaloriesPerUnit() {
        return caloriesPerUnit;
    }

    public Double getTotalCalories() {
        return totalCalories;
    }

    public Double getProteinPerUnit() {
        return proteinPerUnit;
    }

    public Double getTotalProtein() {
        return totalProtein;
    }

    public LocalDate getDate() {
        return date;
    }
}
