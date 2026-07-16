package com.fittrackpro.diet.service;

import com.fittrackpro.diet.dto.FoodNutritionResponse;
import com.fittrackpro.diet.entity.FoodCatalogItem;
import com.fittrackpro.diet.repository.FoodCatalogItemRepository;
import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class DietNutritionCatalogService {

    private static final String GRAM_QUANTITY_HINT = "Enter quantity in grams";

    private final FoodCatalogItemRepository foodCatalogItemRepository;

    public DietNutritionCatalogService(FoodCatalogItemRepository foodCatalogItemRepository) {
        this.foodCatalogItemRepository = foodCatalogItemRepository;
    }

    @PostConstruct
    void seedFoodCatalog() {
        ensureDefaultFoods();
    }

    private void ensureDefaultFoods() {
        defaultFoods().forEach(item -> {
            if (!foodCatalogItemRepository.existsByFoodNameIgnoreCase(item.getFoodName())) {
                foodCatalogItemRepository.save(item);
            }
        });
    }

    public FoodNutritionResponse lookup(String foodName) {
        ensureDefaultFoods();
        if (foodName == null || foodName.isBlank()) {
            throw new IllegalArgumentException("Food name is required");
        }
        String normalized = normalize(foodName);
        for (FoodCatalogItem item : foodCatalogItemRepository.findAllByOrderByFoodNameAsc()) {
            if (matches(normalized, item)) {
                return new FoodNutritionResponse(foodName.trim(), item.getCaloriesPerUnit(),
                        item.getProteinPerUnit(), item.getQuantityHint(),
                        item.getServingUnit(), item.getQuantityReference(),
                        item.getCategory(), item.getCarbsPerUnit(), item.getFatPerUnit(), item.getFiberPerUnit());
            }
        }
        throw new IllegalArgumentException("No nutrition reference found for food: " + foodName);
    }

    public List<FoodNutritionResponse> catalog() {
        ensureDefaultFoods();
        return foodCatalogItemRepository.findAllByOrderByFoodNameAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    private List<FoodCatalogItem> defaultFoods() {
        return List.of(
                count("Egg", 6, 70, "large egg", "1 large egg", "eggs"),
                gram("Chicken Breast", 31, 165, "100 g", "chicken"),
                gram("Fish (Salmon)", 20, 208, "100 g", "fish,salmon"),
                gram("Paneer", 18, 265, "100 g", ""),
                gram("Tofu", 15, 144, "100 g", ""),
                gram("Greek Yogurt", 10, 59, "100 g", ""),
                ml("Milk", 3.4, 42, "100 ml", ""),
                gram("Curd", 11, 98, "100 g", ""),
                gram("Oats", 17, 389, "100 g", ""),
                gram("Brown Rice", 2.6, 111, "100 g cooked", ""),
                gram("White Rice", 2.4, 130, "100 g cooked", "rice"),
                count("Chapati", 3, 120, "medium chapati", "1 medium", ""),
                count("Roti", 3, 110, "medium roti", "1 medium", ""),
                gram("Quinoa", 4.4, 120, "100 g cooked", ""),
                gram("Sweet Potato", 1.6, 86, "100 g", ""),
                gram("Potato", 2, 77, "100 g", ""),
                count("Banana", 1.3, 105, "medium banana", "1 medium", ""),
                count("Apple", 0.5, 95, "medium apple", "1 medium", ""),
                count("Orange", 1.2, 62, "medium orange", "1 medium", ""),
                gram("Mango", 0.8, 60, "100 g", ""),
                gram("Watermelon", 0.6, 30, "100 g", ""),
                gram("Papaya", 0.5, 43, "100 g", ""),
                gram("Avocado", 2, 160, "100 g", ""),
                gram("Almonds", 21, 579, "100 g", ""),
                gram("Peanuts", 26, 567, "100 g", ""),
                gram("Cashews", 18, 553, "100 g", ""),
                gram("Walnuts", 15, 654, "100 g", ""),
                gram("Chia Seeds", 17, 486, "100 g", ""),
                gram("Flax Seeds", 18, 534, "100 g", ""),
                gram("Peanut Butter", 25, 588, "100 g", ""),
                count("Bread (Brown)", 6, 140, "2-slice serving", "2 slices", ""),
                count("Bread (White)", 5, 150, "2-slice serving", "2 slices", ""),
                count("Idli", 2, 58, "piece", "1 piece", ""),
                count("Dosa", 3, 133, "plain dosa", "1 plain dosa", ""),
                gram("Upma", 3, 120, "100 g", ""),
                gram("Poha", 2.5, 130, "100 g", ""),
                gram("Pasta", 5, 131, "100 g cooked", ""),
                gram("Noodles", 4.5, 138, "100 g cooked", ""),
                gram("Soy Chunks", 52, 345, "100 g", ""),
                gram("Chickpeas", 9, 164, "100 g cooked", ""),
                gram("Kidney Beans", 8.7, 127, "100 g cooked", "rajma"),
                gram("Lentils (Dal)", 9, 116, "100 g cooked", "dal"),
                gram("Broccoli", 2.8, 34, "100 g", ""),
                gram("Spinach", 2.9, 23, "100 g", ""),
                gram("Carrot", 0.9, 41, "100 g", ""),
                gram("Cucumber", 0.7, 15, "100 g", ""),
                gram("Tomato", 0.9, 18, "100 g", ""),
                gram("Cheese", 25, 402, "100 g", ""),
                gram("Butter", 0.9, 717, "100 g", ""),
                gram("Dark Chocolate", 4.9, 546, "100 g", "")
        );
    }

    private FoodCatalogItem gram(String foodName, double proteinPer100g, double caloriesPer100g,
                                 String quantityReference, String aliases) {
        return item(foodName, caloriesPer100g / 100.0, proteinPer100g / 100.0,
                GRAM_QUANTITY_HINT, "g", quantityReference, aliases);
    }

    private FoodCatalogItem ml(String foodName, double proteinPer100ml, double caloriesPer100ml,
                               String quantityReference, String aliases) {
        return item(foodName, caloriesPer100ml / 100.0, proteinPer100ml / 100.0,
                "Enter quantity in milliliters", "ml", quantityReference, aliases);
    }

    private FoodCatalogItem count(String foodName, double proteinPerItem, double caloriesPerItem,
                                  String servingUnit, String quantityReference, String aliases) {
        return item(foodName, caloriesPerItem, proteinPerItem,
                "Enter quantity as number of " + servingUnit + "s", servingUnit, quantityReference, aliases);
    }

    private FoodCatalogItem item(String foodName, double caloriesPerUnit, double proteinPerUnit,
                                 String quantityHint, String servingUnit, String quantityReference, String aliases) {
        return new FoodCatalogItem(foodName, caloriesPerUnit, proteinPerUnit,
                quantityHint, servingUnit, quantityReference, aliases, null, null, null, null);
    }

    private FoodNutritionResponse toResponse(FoodCatalogItem item) {
        return new FoodNutritionResponse(item.getFoodName(), item.getCaloriesPerUnit(),
                item.getProteinPerUnit(), item.getQuantityHint(), item.getServingUnit(), item.getQuantityReference(),
                item.getCategory(), item.getCarbsPerUnit(), item.getFatPerUnit(), item.getFiberPerUnit());
    }

    private boolean matches(String normalized, FoodCatalogItem item) {
        if (normalized.contains(normalize(item.getFoodName()))) {
            return true;
        }
        if (item.getAliases() == null || item.getAliases().isBlank()) {
            return false;
        }
        for (String alias : item.getAliases().split(",")) {
            if (!alias.isBlank() && normalized.contains(normalize(alias))) {
                return true;
            }
        }
        return false;
    }

    private String normalize(String foodName) {
        return foodName.trim().toLowerCase(Locale.ROOT);
    }

}
