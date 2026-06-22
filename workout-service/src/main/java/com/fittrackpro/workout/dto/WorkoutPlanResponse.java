package com.fittrackpro.workout.dto;

import java.time.LocalDate;

public class WorkoutPlanResponse {

    private Long id;
    private Long trainerId;
    private Long userId;
    private String workoutName;
    private String description;
    private Integer duration;
    private String difficulty;
    private LocalDate assignedDate;
    private String category;
    private String mainMuscleTarget;
    private Integer estimatedCaloriesBurned;
    private String equipmentNeeded;
    private Boolean completed;

    public WorkoutPlanResponse() {
        // Required by framework serialization or persistence.
    }

    public WorkoutPlanResponse(Long id, Long trainerId, Long userId, String workoutName, String description,
                               Integer duration, String difficulty, LocalDate assignedDate, String category,
                               String mainMuscleTarget, Integer estimatedCaloriesBurned, String equipmentNeeded,
                               Boolean completed) {
        this.id = id;
        this.trainerId = trainerId;
        this.userId = userId;
        this.workoutName = workoutName;
        this.description = description;
        this.duration = duration;
        this.difficulty = difficulty;
        this.assignedDate = assignedDate;
        this.category = category;
        this.mainMuscleTarget = mainMuscleTarget;
        this.estimatedCaloriesBurned = estimatedCaloriesBurned;
        this.equipmentNeeded = equipmentNeeded;
        this.completed = completed;
    }

    public Long getId() {
        return id;
    }

    public Long getTrainerId() {
        return trainerId;
    }

    public Long getUserId() {
        return userId;
    }

    public String getWorkoutName() {
        return workoutName;
    }

    public String getDescription() {
        return description;
    }

    public Integer getDuration() {
        return duration;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public LocalDate getAssignedDate() {
        return assignedDate;
    }

    public String getCategory() {
        return category;
    }

    public String getMainMuscleTarget() {
        return mainMuscleTarget;
    }

    public Integer getEstimatedCaloriesBurned() {
        return estimatedCaloriesBurned;
    }

    public String getEquipmentNeeded() {
        return equipmentNeeded;
    }

    public Boolean getCompleted() {
        return completed;
    }
}
