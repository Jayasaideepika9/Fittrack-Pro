package com.fittrackpro.diet.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class DietLogRequest {

    @NotNull
    private Long userId;

    @NotBlank
    private String foodName;

    @NotNull
    private Double quantity;

    private Double caloriesPerUnit;

    private Double proteinPerUnit;

    private LocalDate date;

    public DietLogRequest() {
        // Required by framework serialization or persistence.
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public Double getQuantity() {
        return quantity;
    }

    public void setQuantity(Double quantity) {
        this.quantity = quantity;
    }

    public Double getCaloriesPerUnit() {
        return caloriesPerUnit;
    }

    public void setCaloriesPerUnit(Double caloriesPerUnit) {
        this.caloriesPerUnit = caloriesPerUnit;
    }

    public Double getProteinPerUnit() {
        return proteinPerUnit;
    }

    public void setProteinPerUnit(Double proteinPerUnit) {
        this.proteinPerUnit = proteinPerUnit;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }
}
