package com.fittrackpro.diet.dto;

public class FoodNutritionResponse {

    private String foodName;
    private Double caloriesPerUnit;
    private Double proteinPerUnit;
    private String quantityHint;
    private String servingUnit;
    private String quantityReference;
    private String category;
    private Double carbsPerUnit;
    private Double fatPerUnit;
    private Double fiberPerUnit;

    public FoodNutritionResponse(String foodName, Double caloriesPerUnit, Double proteinPerUnit, String quantityHint) {
        this(foodName, caloriesPerUnit, proteinPerUnit, quantityHint, "g", quantityHint);
    }

    public FoodNutritionResponse(String foodName, Double caloriesPerUnit, Double proteinPerUnit,
                                 String quantityHint, String servingUnit, String quantityReference) {
        this(foodName, caloriesPerUnit, proteinPerUnit, quantityHint, servingUnit, quantityReference,
                null, null, null, null);
    }

    @SuppressWarnings("java:S107")
    public FoodNutritionResponse(String foodName, Double caloriesPerUnit, Double proteinPerUnit,
                                 String quantityHint, String servingUnit, String quantityReference,
                                 String category, Double carbsPerUnit, Double fatPerUnit, Double fiberPerUnit) {
        this.foodName = foodName;
        this.caloriesPerUnit = caloriesPerUnit;
        this.proteinPerUnit = proteinPerUnit;
        this.quantityHint = quantityHint;
        this.servingUnit = servingUnit;
        this.quantityReference = quantityReference;
        this.category = category;
        this.carbsPerUnit = carbsPerUnit;
        this.fatPerUnit = fatPerUnit;
        this.fiberPerUnit = fiberPerUnit;
    }

    public String getFoodName() {
        return foodName;
    }

    public Double getCaloriesPerUnit() {
        return caloriesPerUnit;
    }

    public Double getProteinPerUnit() {
        return proteinPerUnit;
    }

    public String getQuantityHint() {
        return quantityHint;
    }

    public String getServingUnit() {
        return servingUnit;
    }

    public String getQuantityReference() {
        return quantityReference;
    }

    public String getCategory() {
        return category;
    }

    public Double getCarbsPerUnit() {
        return carbsPerUnit;
    }

    public Double getFatPerUnit() {
        return fatPerUnit;
    }

    public Double getFiberPerUnit() {
        return fiberPerUnit;
    }
}
