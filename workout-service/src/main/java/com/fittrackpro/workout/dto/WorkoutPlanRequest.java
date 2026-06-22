package com.fittrackpro.workout.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class WorkoutPlanRequest {

    @NotNull
    private Long trainerId;

    @NotNull
    private Long userId;

    @NotBlank
    private String workoutName;

    private String description;

    @NotNull
    private Integer duration;

    @NotBlank
    private String difficulty;

    @NotNull
    private LocalDate assignedDate;

    private String category;
    private String mainMuscleTarget;
    private Integer estimatedCaloriesBurned;
    private String equipmentNeeded;

    public WorkoutPlanRequest() {
        // Required by framework serialization or persistence.
    }

    public Long getTrainerId() {
        return trainerId;
    }

    public void setTrainerId(Long trainerId) {
        this.trainerId = trainerId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getWorkoutName() {
        return workoutName;
    }

    public void setWorkoutName(String workoutName) {
        this.workoutName = workoutName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public LocalDate getAssignedDate() {
        return assignedDate;
    }

    public void setAssignedDate(LocalDate assignedDate) {
        this.assignedDate = assignedDate;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getMainMuscleTarget() {
        return mainMuscleTarget;
    }

    public void setMainMuscleTarget(String mainMuscleTarget) {
        this.mainMuscleTarget = mainMuscleTarget;
    }

    public Integer getEstimatedCaloriesBurned() {
        return estimatedCaloriesBurned;
    }

    public void setEstimatedCaloriesBurned(Integer estimatedCaloriesBurned) {
        this.estimatedCaloriesBurned = estimatedCaloriesBurned;
    }

    public String getEquipmentNeeded() {
        return equipmentNeeded;
    }

    public void setEquipmentNeeded(String equipmentNeeded) {
        this.equipmentNeeded = equipmentNeeded;
    }
}
