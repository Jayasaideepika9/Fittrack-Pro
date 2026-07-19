package com.fittrackpro.workout.service;

import com.fittrackpro.workout.dto.WorkoutCompletionRequest;
import com.fittrackpro.workout.dto.WorkoutCompletionResponse;
import com.fittrackpro.workout.dto.WorkoutCatalogResponse;
import com.fittrackpro.workout.dto.WorkoutDailySummaryResponse;
import com.fittrackpro.workout.dto.WorkoutPlanRequest;
import com.fittrackpro.workout.dto.WorkoutPlanResponse;
import com.fittrackpro.workout.entity.WorkoutCompletion;
import com.fittrackpro.workout.entity.WorkoutPlan;
import com.fittrackpro.workout.repository.WorkoutCompletionRepository;
import com.fittrackpro.workout.repository.WorkoutPlanRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class WorkoutService {

    private final WorkoutPlanRepository workoutPlanRepository;
    private final WorkoutCompletionRepository workoutCompletionRepository;
    private final WorkoutCatalogService workoutCatalogService;
    private final NotificationDispatchService notificationDispatchService;

    public WorkoutService(WorkoutPlanRepository workoutPlanRepository,
                          WorkoutCompletionRepository workoutCompletionRepository,
                          WorkoutCatalogService workoutCatalogService,
                          NotificationDispatchService notificationDispatchService) {
        this.workoutPlanRepository = workoutPlanRepository;
        this.workoutCompletionRepository = workoutCompletionRepository;
        this.workoutCatalogService = workoutCatalogService;
        this.notificationDispatchService = notificationDispatchService;
    }

    public WorkoutPlanResponse createWorkout(WorkoutPlanRequest request) {
        WorkoutPlan workoutPlan = new WorkoutPlan();
        workoutPlan.setTrainerId(request.getTrainerId());
        workoutPlan.setUserId(request.getUserId());
        workoutPlan.setWorkoutName(request.getWorkoutName());
        workoutPlan.setDescription(request.getDescription());
        workoutPlan.setDuration(request.getDuration());
        workoutPlan.setDifficulty(request.getDifficulty());
        workoutPlan.setAssignedDate(request.getAssignedDate());
        workoutPlan.setCategory(request.getCategory());
        workoutPlan.setMainMuscleTarget(request.getMainMuscleTarget());
        workoutPlan.setEstimatedCaloriesBurned(request.getEstimatedCaloriesBurned());
        workoutPlan.setEquipmentNeeded(request.getEquipmentNeeded());
        workoutPlan = workoutPlanRepository.save(workoutPlan);
        if (!workoutPlan.getUserId().equals(workoutPlan.getTrainerId())) {
            notificationDispatchService.notifyUser(workoutPlan.getUserId(), "New workout assigned",
                    "Your trainer assigned a new workout for " + workoutPlan.getAssignedDate()
                            + ": " + workoutPlan.getWorkoutName(), "USER_WORKOUT");
        }
        return mapWorkoutPlan(workoutPlan);
    }

    public List<WorkoutPlanResponse> getTrainerWorkouts(Long trainerId) {
        return workoutPlanRepository.findByTrainerId(trainerId).stream().map(this::mapWorkoutPlan).toList();
    }

    public List<WorkoutPlanResponse> getUserWorkouts(Long userId) {
        return workoutPlanRepository.findByUserId(userId).stream().map(this::mapWorkoutPlan).toList();
    }

    public List<WorkoutPlanResponse> getUserWorkouts(Long userId, LocalDate assignedDate) {
        Set<Long> completedWorkoutIds = workoutCompletionRepository.findByUserIdAndCompletedTrueAndDate(userId, assignedDate)
                .stream()
                .map(WorkoutCompletion::getWorkoutId)
                .collect(Collectors.toSet());
        return workoutPlanRepository.findByUserIdAndAssignedDate(userId, assignedDate).stream()
                .map(workoutPlan -> mapWorkoutPlan(workoutPlan, completedWorkoutIds.contains(workoutPlan.getId())))
                .toList();
    }

    public List<WorkoutCatalogResponse> workoutCatalog() {
        return workoutCatalogService.catalog();
    }

    public WorkoutCompletionResponse completeWorkout(WorkoutCompletionRequest request) {
        LocalDate completionDate = request.getDate() != null ? request.getDate() : LocalDate.now();
        WorkoutCompletion completion = workoutCompletionRepository
                .findFirstByUserIdAndWorkoutIdAndDateOrderByIdDesc(request.getUserId(), request.getWorkoutId(), completionDate)
                .orElseGet(WorkoutCompletion::new);
        completion.setUserId(request.getUserId());
        completion.setWorkoutId(request.getWorkoutId());
        completion.setCompleted(Boolean.TRUE.equals(request.getCompleted()));
        completion.setDate(completionDate);
        completion = workoutCompletionRepository.save(completion);
        if (Boolean.TRUE.equals(completion.getCompleted())) {
            WorkoutCompletion savedCompletion = completion;
            workoutPlanRepository.findById(completion.getWorkoutId()).ifPresent(plan ->
                    notifyTrainerAboutCompletion(plan, savedCompletion));
        }
        return mapWorkoutCompletion(completion);
    }

    private void notifyTrainerAboutCompletion(WorkoutPlan plan, WorkoutCompletion completion) {
        if (plan.getTrainerId() == null || plan.getTrainerId().equals(plan.getUserId())) {
            return;
        }
        notificationDispatchService.notifyUser(plan.getTrainerId(), "User completed workout",
                "User #" + completion.getUserId() + " completed workout: " + plan.getWorkoutName(),
                "TRAINER_WORKOUT");
    }

    public List<WorkoutCompletionResponse> getUserCompletions(Long userId) {
        return workoutCompletionRepository.findByUserId(userId).stream().map(this::mapWorkoutCompletion).toList();
    }

    public WorkoutDailySummaryResponse getDailySummary(Long userId, LocalDate date) {
        List<WorkoutCompletion> completions = workoutCompletionRepository.findByUserIdAndCompletedTrueAndDate(userId, date);
        Map<Long, WorkoutPlan> plansById = workoutPlanRepository.findAllById(
                completions.stream().map(WorkoutCompletion::getWorkoutId).collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(WorkoutPlan::getId, Function.identity()));
        double totalCaloriesBurned = completions.stream()
                .map(WorkoutCompletion::getWorkoutId)
                .distinct()
                .map(plansById::get)
                .filter(java.util.Objects::nonNull)
                .map(WorkoutPlan::getEstimatedCaloriesBurned)
                .filter(java.util.Objects::nonNull)
                .mapToDouble(Integer::doubleValue)
                .sum();
        long completedCount = completions.stream().map(WorkoutCompletion::getWorkoutId).distinct().count();
        return new WorkoutDailySummaryResponse(date, completedCount, totalCaloriesBurned);
    }

    public List<WorkoutDailySummaryResponse> getWeeklySummary(Long userId, LocalDate startDate, LocalDate endDate) {
        List<WorkoutCompletion> completions = workoutCompletionRepository.findByUserIdAndDateBetween(userId, startDate, endDate).stream()
                .filter(completion -> Boolean.TRUE.equals(completion.getCompleted()))
                .toList();
        Map<Long, WorkoutPlan> plansById = workoutPlanRepository.findAllById(
                completions.stream().map(WorkoutCompletion::getWorkoutId).collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(WorkoutPlan::getId, Function.identity()));
        return completions.stream()
                .collect(Collectors.groupingBy(WorkoutCompletion::getDate))
                .entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> {
                    List<Long> workoutIds = entry.getValue().stream()
                            .map(WorkoutCompletion::getWorkoutId)
                            .distinct()
                            .toList();
                    double caloriesBurned = workoutIds.stream()
                            .map(plansById::get)
                            .filter(java.util.Objects::nonNull)
                            .map(WorkoutPlan::getEstimatedCaloriesBurned)
                            .filter(java.util.Objects::nonNull)
                            .mapToDouble(Integer::doubleValue)
                            .sum();
                    return new WorkoutDailySummaryResponse(entry.getKey(), workoutIds.size(), caloriesBurned);
                })
                .toList();
    }

    private WorkoutPlanResponse mapWorkoutPlan(WorkoutPlan workoutPlan) {
        return mapWorkoutPlan(workoutPlan, false);
    }

    private WorkoutPlanResponse mapWorkoutPlan(WorkoutPlan workoutPlan, boolean completed) {
        return new WorkoutPlanResponse(
                workoutPlan.getId(),
                workoutPlan.getTrainerId(),
                workoutPlan.getUserId(),
                workoutPlan.getWorkoutName(),
                workoutPlan.getDescription(),
                workoutPlan.getDuration(),
                workoutPlan.getDifficulty(),
                workoutPlan.getAssignedDate(),
                workoutPlan.getCategory(),
                workoutPlan.getMainMuscleTarget(),
                workoutPlan.getEstimatedCaloriesBurned(),
                workoutPlan.getEquipmentNeeded(),
                completed
        );
    }

    private WorkoutCompletionResponse mapWorkoutCompletion(WorkoutCompletion completion) {
        return new WorkoutCompletionResponse(
                completion.getId(),
                completion.getUserId(),
                completion.getWorkoutId(),
                completion.getCompleted(),
                completion.getDate()
        );
    }
}
