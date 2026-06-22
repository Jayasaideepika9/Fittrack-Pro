package com.fittrackpro.workout.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fittrackpro.workout.dto.WorkoutCompletionRequest;
import com.fittrackpro.workout.dto.WorkoutCompletionResponse;
import com.fittrackpro.workout.dto.WorkoutPlanRequest;
import com.fittrackpro.workout.dto.WorkoutPlanResponse;
import com.fittrackpro.workout.entity.WorkoutCompletion;
import com.fittrackpro.workout.entity.WorkoutPlan;
import com.fittrackpro.workout.repository.WorkoutCompletionRepository;
import com.fittrackpro.workout.repository.WorkoutPlanRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WorkoutServiceTest {

    @Mock
    private WorkoutPlanRepository workoutPlanRepository;

    @Mock
    private WorkoutCompletionRepository workoutCompletionRepository;

    @Mock
    private WorkoutCatalogService workoutCatalogService;

    @Mock
    private NotificationDispatchService notificationDispatchService;

    @InjectMocks
    private WorkoutService workoutService;

    @Test
    void createWorkoutShouldReturnSavedPlan() {
        WorkoutPlanRequest request = new WorkoutPlanRequest();
        request.setTrainerId(1L);
        request.setUserId(2L);
        request.setWorkoutName("Cardio");
        request.setDescription("Morning session");
        request.setDuration(30);
        request.setDifficulty("MEDIUM");
        request.setAssignedDate(LocalDate.of(2026, 5, 10));

        when(workoutPlanRepository.save(any(WorkoutPlan.class))).thenAnswer(invocation -> {
            WorkoutPlan plan = invocation.getArgument(0);
            plan.setId(10L);
            return plan;
        });

        WorkoutPlanResponse response = workoutService.createWorkout(request);

        assertEquals(10L, response.getId());
        assertEquals("Cardio", response.getWorkoutName());
        assertEquals(LocalDate.of(2026, 5, 10), response.getAssignedDate());
    }

    @Test
    void completeWorkoutShouldReturnCompletion() {
        WorkoutCompletionRequest request = new WorkoutCompletionRequest();
        request.setUserId(2L);
        request.setWorkoutId(10L);
        request.setCompleted(true);
        request.setDate(LocalDate.of(2026, 4, 8));

        when(workoutCompletionRepository.save(any(WorkoutCompletion.class))).thenAnswer(invocation -> {
            WorkoutCompletion completion = invocation.getArgument(0);
            completion.setId(99L);
            return completion;
        });
        when(workoutCompletionRepository.findFirstByUserIdAndWorkoutIdAndDateOrderByIdDesc(
                2L, 10L, LocalDate.of(2026, 4, 8))).thenReturn(Optional.empty());
        WorkoutPlan plan = new WorkoutPlan();
        plan.setId(10L);
        plan.setTrainerId(1L);
        plan.setWorkoutName("Cardio");
        when(workoutPlanRepository.findById(10L)).thenReturn(Optional.of(plan));

        WorkoutCompletionResponse response = workoutService.completeWorkout(request);

        assertEquals(99L, response.getId());
        assertEquals(true, response.getCompleted());
        verify(notificationDispatchService).notifyUser(
                1L,
                "User completed workout",
                "User #2 completed workout: Cardio",
                "TRAINER_WORKOUT");
    }

    @Test
    void getTrainerWorkoutsShouldMapRepositoryResults() {
        WorkoutPlan plan = new WorkoutPlan();
        plan.setId(10L);
        plan.setTrainerId(1L);
        plan.setUserId(2L);
        plan.setWorkoutName("Strength");
        plan.setDescription("Upper body");
        plan.setDuration(45);
        plan.setDifficulty("HARD");
        plan.setAssignedDate(LocalDate.of(2026, 5, 10));

        when(workoutPlanRepository.findByTrainerId(1L)).thenReturn(List.of(plan));

        List<WorkoutPlanResponse> responses = workoutService.getTrainerWorkouts(1L);

        assertEquals(1, responses.size());
        assertEquals("Strength", responses.get(0).getWorkoutName());
    }
}
