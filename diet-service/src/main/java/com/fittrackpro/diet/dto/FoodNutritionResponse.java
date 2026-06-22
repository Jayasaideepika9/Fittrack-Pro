package com.fittrackpro.diet.dto;

public class FoodNutritionResponse {

    private String foodName;
    private Double caloriesPerUnit;
    private Double proteinPerUnit;
    private String quantityHint;
    private String servingUnit;
    private String quantityReference;

    public FoodNutritionResponse(String foodName, Double caloriesPerUnit, Double proteinPerUnit, String quantityHint) {
        this(foodName, caloriesPerUnit, proteinPerUnit, quantityHint, "g", quantityHint);
    }

    public FoodNutritionResponse(String foodName, Double caloriesPerUnit, Double proteinPerUnit,
                                 String quantityHint, String servingUnit, String quantityReference) {
        this.foodName = foodName;
        this.caloriesPerUnit = caloriesPerUnit;
        this.proteinPerUnit = proteinPerUnit;
        this.quantityHint = quantityHint;
        this.servingUnit = servingUnit;
        this.quantityReference = quantityReference;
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
}
