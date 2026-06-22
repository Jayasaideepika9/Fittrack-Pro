package com.fittrackpro.workout.dto;

public class WorkoutCatalogResponse {

    private String workoutName;
    private String category;
    private String mainMuscleTarget;
    private Integer caloriesBurnedPer30Minutes;
    private String difficulty;
    private String equipmentNeeded;

    public WorkoutCatalogResponse(String workoutName, String category, String mainMuscleTarget,
                                  Integer caloriesBurnedPer30Minutes, String difficulty, String equipmentNeeded) {
        this.workoutName = workoutName;
        this.category = category;
        this.mainMuscleTarget = mainMuscleTarget;
        this.caloriesBurnedPer30Minutes = caloriesBurnedPer30Minutes;
        this.difficulty = difficulty;
        this.equipmentNeeded = equipmentNeeded;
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
}
