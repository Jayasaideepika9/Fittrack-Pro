package com.fittrackpro.workout.controller;

import com.fittrackpro.workout.dto.WorkoutCompletionRequest;
import com.fittrackpro.workout.dto.WorkoutCompletionResponse;
import com.fittrackpro.workout.dto.WorkoutCatalogResponse;
import com.fittrackpro.workout.dto.WorkoutDailySummaryResponse;
import com.fittrackpro.workout.dto.WorkoutPlanRequest;
import com.fittrackpro.workout.dto.WorkoutPlanResponse;
import com.fittrackpro.workout.service.WorkoutService;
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
@RequestMapping("/workouts")
public class WorkoutController {

    private final WorkoutService workoutService;

    public WorkoutController(WorkoutService workoutService) {
        this.workoutService = workoutService;
    }

    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('USER', 'TRAINER')")
    @ResponseStatus(HttpStatus.CREATED)
    public WorkoutPlanResponse createWorkout(@Valid @RequestBody WorkoutPlanRequest request) {
        return workoutService.createWorkout(request);
    }

    @GetMapping("/trainer/{trainerId}")
    @PreAuthorize("hasRole('TRAINER')")
    public List<WorkoutPlanResponse> getTrainerWorkouts(@PathVariable Long trainerId) {
        return workoutService.getTrainerWorkouts(trainerId);
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('USER', 'TRAINER')")
    public List<WorkoutPlanResponse> getUserWorkouts(@PathVariable Long userId,
                                                     @RequestParam(required = false)
                                                     @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (date != null) {
            return workoutService.getUserWorkouts(userId, date);
        }
        return workoutService.getUserWorkouts(userId);
    }

    @GetMapping("/catalog")
    @PreAuthorize("hasAnyRole('USER', 'TRAINER')")
    public List<WorkoutCatalogResponse> workoutCatalog() {
        return workoutService.workoutCatalog();
    }

    @PostMapping("/complete")
    @PreAuthorize("hasAnyRole('USER', 'TRAINER')")
    @ResponseStatus(HttpStatus.CREATED)
    public WorkoutCompletionResponse completeWorkout(@RequestBody WorkoutCompletionRequest request) {
        return workoutService.completeWorkout(request);
    }

    @GetMapping("/user/{userId}/completions")
    @PreAuthorize("hasAnyRole('USER', 'TRAINER')")
    public List<WorkoutCompletionResponse> getUserCompletions(@PathVariable Long userId) {
        return workoutService.getUserCompletions(userId);
    }

    @GetMapping("/user/{userId}/daily")
    @PreAuthorize("hasAnyRole('USER', 'TRAINER')")
    public WorkoutDailySummaryResponse getDailySummary(@PathVariable Long userId,
                                                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return workoutService.getDailySummary(userId, date);
    }

    @GetMapping("/user/{userId}/weekly")
    @PreAuthorize("hasAnyRole('USER', 'TRAINER')")
    public List<WorkoutDailySummaryResponse> getWeeklySummary(@PathVariable Long userId,
                                                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return workoutService.getWeeklySummary(userId, startDate, endDate);
    }
}
