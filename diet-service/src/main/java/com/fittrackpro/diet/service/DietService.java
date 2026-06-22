package com.fittrackpro.diet.service;

import com.fittrackpro.diet.dto.DailyCaloriesResponse;
import com.fittrackpro.diet.dto.DietLogRequest;
import com.fittrackpro.diet.dto.DietLogResponse;
import com.fittrackpro.diet.dto.DietPlanCompletionRequest;
import com.fittrackpro.diet.dto.DietPlanCompletionResponse;
import com.fittrackpro.diet.dto.DietPlanRequest;
import com.fittrackpro.diet.dto.DietPlanResponse;
import com.fittrackpro.diet.dto.FoodNutritionResponse;
import com.fittrackpro.diet.dto.WeeklyCaloriesResponse;
import com.fittrackpro.diet.entity.DietLog;
import com.fittrackpro.diet.entity.DietPlanCompletion;
import com.fittrackpro.diet.entity.DietPlan;
import com.fittrackpro.diet.repository.DietLogRepository;
import com.fittrackpro.diet.repository.DietPlanCompletionRepository;
import com.fittrackpro.diet.repository.DietPlanRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class DietService {

    private final DietLogRepository dietLogRepository;
    private final DietPlanRepository dietPlanRepository;
    private final DietPlanCompletionRepository dietPlanCompletionRepository;
    private final DietNutritionCatalogService dietNutritionCatalogService;
    private final NotificationDispatchService notificationDispatchService;

    public DietService(DietLogRepository dietLogRepository, DietPlanRepository dietPlanRepository,
                       DietPlanCompletionRepository dietPlanCompletionRepository,
                       DietNutritionCatalogService dietNutritionCatalogService,
                       NotificationDispatchService notificationDispatchService) {
        this.dietLogRepository = dietLogRepository;
        this.dietPlanRepository = dietPlanRepository;
        this.dietPlanCompletionRepository = dietPlanCompletionRepository;
        this.dietNutritionCatalogService = dietNutritionCatalogService;
        this.notificationDispatchService = notificationDispatchService;
    }

    public DietPlanResponse createPlan(DietPlanRequest request) {
        DietPlan plan = new DietPlan();
        plan.setTrainerId(request.getTrainerId());
        plan.setUserId(request.getUserId());
        plan.setPlanName(request.getPlanName());
        plan.setDescription(request.getDescription());
        plan.setTargetCalories(request.getTargetCalories());
        plan.setAssignedDate(request.getAssignedDate());
        plan = dietPlanRepository.save(plan);
        notificationDispatchService.notifyUser(plan.getUserId(), "New diet assigned",
                "Your trainer assigned a new diet plan for " + plan.getAssignedDate() + ": " + plan.getPlanName(),
                "USER_DIET");
        return mapPlan(plan);
    }

    public List<DietPlanResponse> getTrainerPlans(Long trainerId) {
        return dietPlanRepository.findByTrainerId(trainerId).stream().map(this::mapPlan).toList();
    }

    public List<DietPlanResponse> getUserPlans(Long userId) {
        return dietPlanRepository.findByUserId(userId).stream().map(this::mapPlan).toList();
    }

    public List<DietPlanResponse> getUserPlans(Long userId, LocalDate assignedDate) {
        return dietPlanRepository.findByUserIdAndAssignedDate(userId, assignedDate).stream()
                .map(this::mapPlan)
                .toList();
    }

    public DietPlanCompletionResponse completeDietPlan(DietPlanCompletionRequest request) {
        DietPlanCompletion completion = new DietPlanCompletion();
        completion.setUserId(request.getUserId());
        completion.setDietPlanId(request.getDietPlanId());
        completion.setCompleted(Boolean.TRUE.equals(request.getCompleted()));
        completion.setDate(request.getDate() != null ? request.getDate() : LocalDate.now());
        completion = dietPlanCompletionRepository.save(completion);
        if (Boolean.TRUE.equals(completion.getCompleted())) {
            DietPlanCompletion savedCompletion = completion;
            dietPlanRepository.findById(completion.getDietPlanId()).ifPresent(plan ->
                    notificationDispatchService.notifyUser(plan.getTrainerId(), "User completed diet",
                            "User #" + savedCompletion.getUserId() + " completed diet plan: " + plan.getPlanName(),
                            "TRAINER_DIET"));
        }
        return mapPlanCompletion(completion);
    }

    public List<DietPlanCompletionResponse> getUserPlanCompletions(Long userId) {
        return dietPlanCompletionRepository.findByUserId(userId).stream().map(this::mapPlanCompletion).toList();
    }

    public DietLogResponse createLog(DietLogRequest request) {
        FoodNutritionResponse nutrition = resolveNutrition(request);
        double totalCalories = request.getQuantity() * nutrition.getCaloriesPerUnit();
        double totalProtein = request.getQuantity() * nutrition.getProteinPerUnit();
        DietLog log = new DietLog();
        log.setUserId(request.getUserId());
        log.setFoodName(request.getFoodName());
        log.setQuantity(request.getQuantity());
        log.setCaloriesPerUnit(nutrition.getCaloriesPerUnit());
        log.setTotalCalories(totalCalories);
        log.setProteinPerUnit(nutrition.getProteinPerUnit());
        log.setTotalProtein(totalProtein);
        log.setDate(request.getDate() != null ? request.getDate() : LocalDate.now());
        log = dietLogRepository.save(log);
        notificationDispatchService.notifyUser(log.getUserId(), "Diet log captured",
                "Tracked " + log.getFoodName() + " with " + totalProtein + "g protein for the day.",
                "DIET_LOG");
        return mapToResponse(log);
    }

    public List<DietLogResponse> getDailyLogs(Long userId, LocalDate date) {
        return dietLogRepository.findByUserIdAndDate(userId, date).stream().map(this::mapToResponse).toList();
    }

    public DailyCaloriesResponse getDailyCalories(Long userId, LocalDate date) {
        List<DietLog> logs = dietLogRepository.findByUserIdAndDate(userId, date);
        double totalCalories = logs.stream().mapToDouble(DietLog::getTotalCalories).sum();
        double totalProtein = logs.stream().mapToDouble(log -> log.getTotalProtein() != null ? log.getTotalProtein() : 0D).sum();
        return new DailyCaloriesResponse(userId, date, totalCalories, totalProtein);
    }

    public List<WeeklyCaloriesResponse> getWeeklyCalories(Long userId, LocalDate startDate, LocalDate endDate) {
        return dietLogRepository.findByUserIdAndDateBetween(userId, startDate, endDate).stream()
                .collect(Collectors.groupingBy(DietLog::getDate))
                .entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> new WeeklyCaloriesResponse(
                        entry.getKey(),
                        entry.getValue().stream().mapToDouble(DietLog::getTotalCalories).sum(),
                        entry.getValue().stream().mapToDouble(log -> log.getTotalProtein() != null ? log.getTotalProtein() : 0D).sum()
                ))
                .toList();
    }

    public FoodNutritionResponse lookupNutrition(String foodName) {
        return dietNutritionCatalogService.lookup(foodName);
    }

    public List<FoodNutritionResponse> nutritionCatalog() {
        return dietNutritionCatalogService.catalog();
    }

    private DietLogResponse mapToResponse(DietLog log) {
        return new DietLogResponse(
                log.getId(),
                log.getUserId(),
                log.getFoodName(),
                log.getQuantity(),
                log.getCaloriesPerUnit(),
                log.getTotalCalories(),
                log.getProteinPerUnit(),
                log.getTotalProtein(),
                log.getDate()
        );
    }

    private DietPlanResponse mapPlan(DietPlan plan) {
        return new DietPlanResponse(
                plan.getId(),
                plan.getTrainerId(),
                plan.getUserId(),
                plan.getPlanName(),
                plan.getDescription(),
                plan.getTargetCalories(),
                plan.getAssignedDate()
        );
    }

    private DietPlanCompletionResponse mapPlanCompletion(DietPlanCompletion completion) {
        return new DietPlanCompletionResponse(
                completion.getId(),
                completion.getUserId(),
                completion.getDietPlanId(),
                completion.getCompleted(),
                completion.getDate()
        );
    }

    private FoodNutritionResponse resolveNutrition(DietLogRequest request) {
        if (request.getCaloriesPerUnit() != null && request.getProteinPerUnit() != null) {
            return new FoodNutritionResponse(request.getFoodName(), request.getCaloriesPerUnit(),
                    request.getProteinPerUnit(), "Custom values supplied");
        }
        return dietNutritionCatalogService.lookup(request.getFoodName());
    }
}
