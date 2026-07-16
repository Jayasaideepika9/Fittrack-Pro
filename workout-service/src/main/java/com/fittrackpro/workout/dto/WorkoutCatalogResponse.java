package com.fittrackpro.workout.dto;

public class WorkoutCatalogResponse {

    private String workoutName;
    private String category;
    private String mainMuscleTarget;
    private Integer caloriesBurnedPer30Minutes;
    private String difficulty;
    private String equipmentNeeded;
    private Integer defaultSets;
    private String defaultReps;
    private Integer durationMinutes;
    private String description;

    public WorkoutCatalogResponse(String workoutName, String category, String mainMuscleTarget,
                                  Integer caloriesBurnedPer30Minutes, String difficulty, String equipmentNeeded) {
        this(workoutName, category, mainMuscleTarget, caloriesBurnedPer30Minutes, difficulty, equipmentNeeded,
                null, null, null, null);
    }

    @SuppressWarnings("java:S107")
    public WorkoutCatalogResponse(String workoutName, String category, String mainMuscleTarget,
                                  Integer caloriesBurnedPer30Minutes, String difficulty, String equipmentNeeded,
                                  Integer defaultSets, String defaultReps, Integer durationMinutes, String description) {
        this.workoutName = workoutName;
        this.category = category;
        this.mainMuscleTarget = mainMuscleTarget;
        this.caloriesBurnedPer30Minutes = caloriesBurnedPer30Minutes;
        this.difficulty = difficulty;
        this.equipmentNeeded = equipmentNeeded;
        this.defaultSets = defaultSets;
        this.defaultReps = defaultReps;
        this.durationMinutes = durationMinutes;
        this.description = description;
    }

    public String getWorkoutName() {
        return workoutName;
    }

    public String getCategory() {
        return category;
    }

    public String getMainMuscleTarget() {
        return mainMuscleTarget;
    }

    public Integer getCaloriesBurnedPer30Minutes() {
        return caloriesBurnedPer30Minutes;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getEquipmentNeeded() {
        return equipmentNeeded;
    }

    public Integer getDefaultSets() {
        return defaultSets;
    }

    public String getDefaultReps() {
        return defaultReps;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public String getDescription() {
        return description;
    }
}
