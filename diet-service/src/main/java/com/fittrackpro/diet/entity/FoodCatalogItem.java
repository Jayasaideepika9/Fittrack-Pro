package com.fittrackpro.diet.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "food_catalog_items")
public class FoodCatalogItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String foodName;

    private Double caloriesPerUnit;
    private Double proteinPerUnit;
    private String quantityHint;
    private String servingUnit;
    private String quantityReference;
    private String aliases;
    private String category;
    private Double carbsPerUnit;
    private Double fatPerUnit;
    private Double fiberPerUnit;

    public FoodCatalogItem() {
        // Required by JPA.
    }

    public FoodCatalogItem(String foodName, Double caloriesPerUnit, Double proteinPerUnit,
                           String quantityHint, String servingUnit, String quantityReference, String aliases) {
        this.foodName = foodName;
        this.caloriesPerUnit = caloriesPerUnit;
        this.proteinPerUnit = proteinPerUnit;
        this.quantityHint = quantityHint;
        this.servingUnit = servingUnit;
        this.quantityReference = quantityReference;
        this.aliases = aliases;
    }

    @SuppressWarnings("java:S107")
    public FoodCatalogItem(String foodName, Double caloriesPerUnit, Double proteinPerUnit,
                           String quantityHint, String servingUnit, String quantityReference, String aliases,
                           String category, Double carbsPerUnit, Double fatPerUnit, Double fiberPerUnit) {
        this(foodName, caloriesPerUnit, proteinPerUnit, quantityHint, servingUnit, quantityReference, aliases);
        this.category = category;
        this.carbsPerUnit = carbsPerUnit;
        this.fatPerUnit = fatPerUnit;
        this.fiberPerUnit = fiberPerUnit;
    }

    public Long getId() {
        return id;
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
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

    public String getQuantityHint() {
        return quantityHint;
    }

    public void setQuantityHint(String quantityHint) {
        this.quantityHint = quantityHint;
    }

    public String getServingUnit() {
        return servingUnit;
    }

    public void setServingUnit(String servingUnit) {
        this.servingUnit = servingUnit;
    }

    public String getQuantityReference() {
        return quantityReference;
    }

    public void setQuantityReference(String quantityReference) {
        this.quantityReference = quantityReference;
    }

    public String getAliases() {
        return aliases;
    }

    public void setAliases(String aliases) {
        this.aliases = aliases;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Double getCarbsPerUnit() {
        return carbsPerUnit;
    }

    public void setCarbsPerUnit(Double carbsPerUnit) {
        this.carbsPerUnit = carbsPerUnit;
    }

    public Double getFatPerUnit() {
        return fatPerUnit;
    }

    public void setFatPerUnit(Double fatPerUnit) {
        this.fatPerUnit = fatPerUnit;
    }

    public Double getFiberPerUnit() {
        return fiberPerUnit;
    }

    public void setFiberPerUnit(Double fiberPerUnit) {
        this.fiberPerUnit = fiberPerUnit;
    }
}
