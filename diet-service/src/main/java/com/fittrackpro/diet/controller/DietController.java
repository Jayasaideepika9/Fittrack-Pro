package com.fittrackpro.diet.controller;

import com.fittrackpro.diet.dto.DailyCaloriesResponse;
import com.fittrackpro.diet.dto.DietLogRequest;
import com.fittrackpro.diet.dto.DietLogResponse;
import com.fittrackpro.diet.dto.DietPlanCompletionRequest;
import com.fittrackpro.diet.dto.DietPlanCompletionResponse;
import com.fittrackpro.diet.dto.DietPlanRequest;
import com.fittrackpro.diet.dto.DietPlanResponse;
import com.fittrackpro.diet.dto.FoodNutritionResponse;
import com.fittrackpro.diet.dto.WeeklyCaloriesResponse;
import com.fittrackpro.diet.service.DietService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/diet")
public class DietController {

    private final DietService dietService;

    public DietController(DietService dietService) {
        this.dietService = dietService;
    }

    @PostMapping("/plans")
    @PreAuthorize("hasRole('TRAINER')")
    @ResponseStatus(HttpStatus.CREATED)
    public DietPlanResponse createPlan(@Valid @RequestBody DietPlanRequest request) {
        return dietService.createPlan(request);
    }

    @GetMapping("/trainer/{trainerId}/plans")
    @PreAuthorize("hasRole('TRAINER')")
    public List<DietPlanResponse> getTrainerPlans(@PathVariable Long trainerId) {
        return dietService.getTrainerPlans(trainerId);
    }

    @GetMapping("/user/{userId}/plans")
    @PreAuthorize("hasAnyRole('USER', 'TRAINER')")
    public List<DietPlanResponse> getUserPlans(@PathVariable Long userId,
                                               @RequestParam(required = false)
                                               @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (date != null) {
            return dietService.getUserPlans(userId, date);
        }
        return dietService.getUserPlans(userId);
    }

    @PostMapping("/plans/complete")
    @PreAuthorize("hasAnyRole('USER', 'TRAINER')")
    @ResponseStatus(HttpStatus.CREATED)
    public DietPlanCompletionResponse completeDietPlan(@RequestBody DietPlanCompletionRequest request) {
        return dietService.completeDietPlan(request);
    }

    @GetMapping("/user/{userId}/plan-completions")
    @PreAuthorize("hasAnyRole('USER', 'TRAINER')")
    public List<DietPlanCompletionResponse> getUserPlanCompletions(@PathVariable Long userId) {
        return dietService.getUserPlanCompletions(userId);
    }

    @PostMapping("/log")
    @PreAuthorize("hasAnyRole('USER', 'TRAINER')")
    @ResponseStatus(HttpStatus.CREATED)
    public DietLogResponse createLog(@Valid @RequestBody DietLogRequest request) {
        return dietService.createLog(request);
    }

    @GetMapping("/user/{userId}/daily")
    @PreAuthorize("hasAnyRole('USER', 'TRAINER')")
    public List<DietLogResponse> getDailyLogs(@PathVariable Long userId,
                                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return dietService.getDailyLogs(userId, date);
    }

    @GetMapping("/user/{userId}/totalCalories")
    @PreAuthorize("hasAnyRole('USER', 'TRAINER')")
    public DailyCaloriesResponse getDailyCalories(@PathVariable Long userId,
                                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return dietService.getDailyCalories(userId, date);
    }

    @GetMapping("/user/{userId}/weekly")
    @PreAuthorize("hasAnyRole('USER', 'TRAINER')")
    public List<WeeklyCaloriesResponse> getWeeklyCalories(@PathVariable Long userId,
                                                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return dietService.getWeeklyCalories(userId, startDate, endDate);
    }

    @GetMapping("/nutrition/lookup")
    @PreAuthorize("hasAnyRole('USER', 'TRAINER')")
    public FoodNutritionResponse lookupNutrition(@RequestParam String foodName) {
        return dietService.lookupNutrition(foodName);
    }

    @GetMapping("/nutrition/catalog")
    @PreAuthorize("hasAnyRole('USER', 'TRAINER')")
    public List<FoodNutritionResponse> nutritionCatalog() {
        return dietService.nutritionCatalog();
    }
}
