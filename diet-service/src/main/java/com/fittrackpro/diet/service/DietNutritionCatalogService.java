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
            var existing = foodCatalogItemRepository.findByFoodNameIgnoreCase(item.getFoodName());
            if (existing.isEmpty()) {
                foodCatalogItemRepository.save(item);
            } else if (hasMissingFullNutrition(existing.get())) {
                FoodCatalogItem stored = existing.get();
                stored.setCategory(firstPresent(stored.getCategory(), item.getCategory()));
                stored.setCarbsPerUnit(firstPresent(stored.getCarbsPerUnit(), item.getCarbsPerUnit()));
                stored.setFatPerUnit(firstPresent(stored.getFatPerUnit(), item.getFatPerUnit()));
                stored.setFiberPerUnit(firstPresent(stored.getFiberPerUnit(), item.getFiberPerUnit()));
                foodCatalogItemRepository.save(stored);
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
                gram("Dark Chocolate", 4.9, 546, "100 g", ""),
                gram("Egg Whites", 11, 52, "100 g", "egg white"),
                gram("Turkey Breast", 29, 135, "100 g", "turkey"),
                gram("Lean Beef", 26, 217, "100 g", "beef"),
                gram("Tuna", 29, 132, "100 g", ""),
                gram("Prawns", 24, 99, "100 g", "shrimp"),
                gram("Whey Protein", 80, 400, "100 g", "protein powder"),
                gram("Cottage Cheese", 11, 98, "100 g", ""),
                gram("Low Fat Paneer", 20, 180, "100 g", "paneer low fat"),
                gram("Moong Dal", 7, 105, "100 g cooked", ""),
                gram("Masoor Dal", 9, 116, "100 g cooked", ""),
                gram("Black Beans", 8.9, 132, "100 g cooked", ""),
                gram("Green Peas", 5, 81, "100 g", ""),
                gram("Corn", 3.4, 96, "100 g", ""),
                gram("Millet", 3.5, 119, "100 g cooked", ""),
                gram("Ragi", 7.3, 336, "100 g", ""),
                gram("Whole Wheat Bread", 13, 247, "100 g", ""),
                gram("Granola", 10, 471, "100 g", ""),
                gram("Muesli", 11, 340, "100 g", ""),
                gram("Peanut Chikki", 12, 450, "100 g", ""),
                gram("Pistachios", 20, 560, "100 g", ""),
                gram("Dates", 2.5, 282, "100 g", ""),
                gram("Raisins", 3.1, 299, "100 g", ""),
                gram("Blueberries", 0.7, 57, "100 g", ""),
                gram("Strawberries", 0.7, 32, "100 g", ""),
                gram("Pomegranate", 1.7, 83, "100 g", ""),
                gram("Grapes", 0.7, 69, "100 g", ""),
                gram("Pineapple", 0.5, 50, "100 g", ""),
                gram("Kiwi", 1.1, 61, "100 g", ""),
                gram("Beetroot", 1.6, 43, "100 g", ""),
                gram("Cauliflower", 1.9, 25, "100 g", ""),
                gram("Cabbage", 1.3, 25, "100 g", ""),
                gram("Capsicum", 1, 31, "100 g", "bell pepper"),
                gram("Mushrooms", 3.1, 22, "100 g", ""),
                gram("Onion", 1.1, 40, "100 g", ""),
                gram("Green Beans", 1.8, 31, "100 g", ""),
                gram("Pumpkin", 1, 26, "100 g", ""),
                gram("Olive Oil", 0, 884, "100 g", ""),
                gram("Coconut Oil", 0, 862, "100 g", ""),
                gram("Ghee", 0, 900, "100 g", ""),
                gram("Hummus", 8, 166, "100 g", ""),
                gram("Sambar", 3.5, 70, "100 g", ""),
                gram("Dal Tadka", 6, 120, "100 g", ""),
                gram("Vegetable Curry", 2, 95, "100 g", ""),
                gram("Chicken Curry", 15, 180, "100 g", ""),
                gram("Fish Curry", 14, 160, "100 g", ""),
                gram("Biryani", 8, 180, "100 g", ""),
                gram("Sprouts", 4, 30, "100 g", ""),
                ml("Coconut Water", 0.7, 19, "100 ml", ""),
                ml("Buttermilk", 3.3, 40, "100 ml", ""),
                ml("Green Tea", 0, 1, "100 ml", "")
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
        String category = inferCategory(foodName);
        double fatPerUnit = estimateFatPerUnit(foodName, category, caloriesPerUnit);
        double carbsPerUnit = Math.max(0, (caloriesPerUnit - (proteinPerUnit * 4) - (fatPerUnit * 9)) / 4);
        double fiberPerUnit = estimateFiberPerUnit(category, servingUnit);
        return new FoodCatalogItem(foodName, caloriesPerUnit, proteinPerUnit,
                quantityHint, servingUnit, quantityReference, aliases, category,
                roundMacro(carbsPerUnit), roundMacro(fatPerUnit), roundMacro(fiberPerUnit));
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

    private boolean hasMissingFullNutrition(FoodCatalogItem item) {
        return item.getCategory() == null || item.getCategory().isBlank()
                || item.getCarbsPerUnit() == null
                || item.getFatPerUnit() == null
                || item.getFiberPerUnit() == null;
    }

    private <T> T firstPresent(T current, T fallback) {
        return current != null ? current : fallback;
    }

    private String firstPresent(String current, String fallback) {
        return current != null && !current.isBlank() ? current : fallback;
    }

    private String inferCategory(String foodName) {
        String name = normalize(foodName);
        if (name.contains("chicken") || name.contains("fish") || name.contains("egg")
                || name.contains("tuna") || name.contains("prawns") || name.contains("beef")
                || name.contains("turkey") || name.contains("whey") || name.contains("soy")) {
            return "Protein";
        }
        if (name.contains("milk") || name.contains("curd") || name.contains("yogurt")
                || name.contains("cheese") || name.contains("paneer")) {
            return "Dairy";
        }
        if (name.contains("rice") || name.contains("oats") || name.contains("bread")
                || name.contains("chapati") || name.contains("roti") || name.contains("pasta")
                || name.contains("noodles") || name.contains("millet") || name.contains("ragi")
                || name.contains("granola") || name.contains("muesli")) {
            return "Grain";
        }
        if (name.contains("almonds") || name.contains("peanuts") || name.contains("cashews")
                || name.contains("walnuts") || name.contains("seeds") || name.contains("butter")
                || name.contains("oil") || name.contains("ghee") || name.contains("pistachios")) {
            return "Fats";
        }
        if (name.contains("banana") || name.contains("apple") || name.contains("orange")
                || name.contains("mango") || name.contains("watermelon") || name.contains("papaya")
                || name.contains("avocado") || name.contains("dates") || name.contains("raisins")
                || name.contains("berries") || name.contains("strawberries") || name.contains("grapes")
                || name.contains("pineapple") || name.contains("kiwi") || name.contains("pomegranate")) {
            return "Fruit";
        }
        if (name.contains("dal") || name.contains("beans") || name.contains("chickpeas")
                || name.contains("lentils") || name.contains("peas") || name.contains("hummus")
                || name.contains("sprouts")) {
            return "Legume";
        }
        if (name.contains("tea") || name.contains("water") || name.contains("buttermilk")) {
            return "Beverage";
        }
        return "Vegetable";
    }

    private double estimateFatPerUnit(String foodName, String category, double caloriesPerUnit) {
        String name = normalize(foodName);
        if ("Fats".equals(category)) {
            return caloriesPerUnit / 12.0;
        }
        if ("Protein".equals(category) || "Dairy".equals(category)) {
            return caloriesPerUnit / 40.0;
        }
        if (name.contains("avocado")) {
            return caloriesPerUnit / 11.0;
        }
        return caloriesPerUnit / 100.0;
    }

    private double estimateFiberPerUnit(String category, String servingUnit) {
        double base = switch (category) {
            case "Fruit", "Vegetable", "Legume" -> 0.03;
            case "Grain" -> 0.015;
            case "Fats" -> 0.01;
            default -> 0.0;
        };
        return "g".equals(servingUnit) || "ml".equals(servingUnit) ? base : base * 100;
    }

    private double roundMacro(double value) {
        return Math.round(value * 1000.0) / 1000.0;
    }

}
