package com.fittrackpro.workout.dto;

import java.time.LocalDate;

public class WorkoutCompletionResponse {

    private Long id;
    private Long userId;
    private Long workoutId;
    private Boolean completed;
    private LocalDate date;

    public WorkoutCompletionResponse() {
        // Required by framework serialization or persistence.
    }

    public WorkoutCompletionResponse(Long id, Long userId, Long workoutId, Boolean completed, LocalDate date) {
        this.id = id;
        this.userId = userId;
        this.workoutId = workoutId;
        this.completed = completed;
        this.date = date;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getWorkoutId() {
        return workoutId;
    }

    public Boolean getCompleted() {
        return completed;
    }

    public LocalDate getDate() {
        return date;
    }
}
