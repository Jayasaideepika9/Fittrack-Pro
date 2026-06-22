package com.fittrackpro.workout.dto;

import java.time.LocalDate;

public class WorkoutCompletionRequest {

    private Long userId;
    private Long workoutId;
    private Boolean completed;
    private LocalDate date;

    public WorkoutCompletionRequest() {
        // Required by framework serialization or persistence.
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getWorkoutId() {
        return workoutId;
    }

    public void setWorkoutId(Long workoutId) {
        this.workoutId = workoutId;
    }

    public Boolean getCompleted() {
        return completed;
    }

    public void setCompleted(Boolean completed) {
        this.completed = completed;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }
}
