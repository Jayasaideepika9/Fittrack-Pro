package com.fittrackpro.diet.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fittrackpro.diet.dto.DailyCaloriesResponse;
import com.fittrackpro.diet.dto.DietLogRequest;
import com.fittrackpro.diet.dto.DietLogResponse;
import com.fittrackpro.diet.dto.DietPlanCompletionRequest;
import com.fittrackpro.diet.dto.DietPlanCompletionResponse;
import com.fittrackpro.diet.dto.DietPlanRequest;
import com.fittrackpro.diet.dto.DietPlanResponse;
import com.fittrackpro.diet.dto.FoodNutritionResponse;
import com.fittrackpro.diet.entity.DietLog;
import com.fittrackpro.diet.entity.DietPlan;
import com.fittrackpro.diet.entity.DietPlanCompletion;
import com.fittrackpro.diet.entity.FoodCatalogItem;
import com.fittrackpro.diet.repository.DietLogRepository;
import com.fittrackpro.diet.repository.FoodCatalogItemRepository;
import com.fittrackpro.diet.repository.DietPlanCompletionRepository;
import com.fittrackpro.diet.repository.DietPlanRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DietServiceTest {

    @Mock
    private DietLogRepository dietLogRepository;

    @Mock
    private DietPlanRepository dietPlanRepository;

    @Mock
    private DietPlanCompletionRepository dietPlanCompletionRepository;

    @Mock
    private DietNutritionCatalogService dietNutritionCatalogService;

    @Mock
    private NotificationDispatchService notificationDispatchService;

    @InjectMocks
    private DietService dietService;

    @Test
    void createPlanShouldReturnSavedPlan() {
        DietPlanRequest request = new DietPlanRequest();
        request.setTrainerId(1L);
        request.setUserId(2L);
        request.setPlanName("Lean Plan");
        request.setDescription("Protein focused");
        request.setTargetCalories(1800);
        request.setAssignedDate(LocalDate.of(2026, 5, 10));

        when(dietPlanRepository.save(any(DietPlan.class))).thenAnswer(invocation -> {
            DietPlan plan = invocation.getArgument(0);
            plan.setId(5L);
            return plan;
        });

        DietPlanResponse response = dietService.createPlan(request);

        assertEquals(5L, response.getId());
        assertEquals(1800, response.getTargetCalories());
        assertEquals(LocalDate.of(2026, 5, 10), response.getAssignedDate());
    }

    @Test
    void createLogShouldCalculateTotalCalories() {
        DietLogRequest request = new DietLogRequest();
        request.setUserId(2L);
        request.setFoodName("Rice");
        request.setQuantity(2.0);
        request.setDate(LocalDate.of(2026, 4, 8));

        when(dietNutritionCatalogService.lookup("Rice"))
                .thenReturn(new FoodNutritionResponse("Rice", 120.0, 8.0, "Enter quantity in grams"));

        when(dietLogRepository.save(any(DietLog.class))).thenAnswer(invocation -> {
            DietLog log = invocation.getArgument(0);
            log.setId(9L);
            return log;
        });

        DietLogResponse response = dietService.createLog(request);

        assertEquals(240.0, response.getTotalCalories());
        assertEquals(16.0, response.getTotalProtein());
        assertEquals(9L, response.getId());
    }

    @Test
    void completeDietPlanShouldNotifyTrainer() {
        DietPlanCompletionRequest request = new DietPlanCompletionRequest();
        request.setUserId(2L);
        request.setDietPlanId(5L);
        request.setCompleted(true);
        request.setDate(LocalDate.of(2026, 4, 8));

        DietPlan plan = new DietPlan();
        plan.setId(5L);
        plan.setTrainerId(1L);
        plan.setPlanName("Lean Plan");

        when(dietPlanCompletionRepository.save(any(DietPlanCompletion.class))).thenAnswer(invocation -> {
            DietPlanCompletion completion = invocation.getArgument(0);
            completion.setId(11L);
            return completion;
        });
        when(dietPlanRepository.findById(5L)).thenReturn(Optional.of(plan));

        DietPlanCompletionResponse response = dietService.completeDietPlan(request);

        assertEquals(11L, response.getId());
        assertEquals(true, response.getCompleted());
        verify(notificationDispatchService).notifyUser(
                1L,
                "User completed diet",
                "User #2 completed diet plan: Lean Plan",
                "TRAINER_DIET");
    }

    @Test
    void getDailyCaloriesShouldSumLogs() {
        DietLog log1 = new DietLog();
        log1.setTotalCalories(200.0);
        log1.setTotalProtein(12.0);
        DietLog log2 = new DietLog();
        log2.setTotalCalories(300.0);
        log2.setTotalProtein(18.0);

        when(dietLogRepository.findByUserIdAndDate(2L, LocalDate.of(2026, 4, 8))).thenReturn(List.of(log1, log2));

        DailyCaloriesResponse response = dietService.getDailyCalories(2L, LocalDate.of(2026, 4, 8));

        assertEquals(500.0, response.getTotalCalories());
        assertEquals(30.0, response.getTotalProtein());
    }

    @Test
    void nutritionCatalogShouldFindKnownFoodAndRejectUnknownFood() {
        FoodCatalogItemRepository repository = org.mockito.Mockito.mock(FoodCatalogItemRepository.class);
        DietNutritionCatalogService catalogService = new DietNutritionCatalogService(repository);
        when(repository.findAllByOrderByFoodNameAsc()).thenReturn(List.of(
                new FoodCatalogItem("White Rice", 1.30, 0.024, "Enter quantity in grams",
                        "g", "100 g cooked", "rice"),
                new FoodCatalogItem("Egg", 70.0, 6.0, "Enter quantity as number of large eggs",
                        "large egg", "1 large egg", "eggs")
        ));

        FoodNutritionResponse rice = catalogService.lookup("steamed rice bowl");
        FoodNutritionResponse eggs = catalogService.lookup("eggs");

        assertEquals("steamed rice bowl", rice.getFoodName());
        assertEquals(1.30, rice.getCaloriesPerUnit());
        assertEquals(0.024, rice.getProteinPerUnit(), 0.0001);
        assertEquals("Enter quantity in grams", rice.getQuantityHint());
        assertEquals(70.0, eggs.getCaloriesPerUnit());
        assertEquals(6.0, eggs.getProteinPerUnit());
        assertEquals("large egg", eggs.getServingUnit());
        assertThrows(IllegalArgumentException.class, () -> catalogService.lookup("unknown food"));
        assertThrows(IllegalArgumentException.class, () -> catalogService.lookup(" "));
    }
}
