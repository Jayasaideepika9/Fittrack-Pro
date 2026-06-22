package com.fittrackpro.workout.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "workout_catalog_items")
public class WorkoutCatalogItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String workoutName;

    private String category;
    private String mainMuscleTarget;
    private Integer estimatedCaloriesBurned;
    private String difficulty;
    private String equipmentNeeded;

    public WorkoutCatalogItem() {
        // Required by JPA.
    }

    public WorkoutCatalogItem(String workoutName, String category, String mainMuscleTarget,
                              Integer estimatedCaloriesBurned, String difficulty, String equipmentNeeded) {
        this.workoutName = workoutName;
        this.category = category;
        this.mainMuscleTarget = mainMuscleTarget;
        this.estimatedCaloriesBurned = estimatedCaloriesBurned;
        this.difficulty = difficulty;
        this.equipmentNeeded = equipmentNeeded;
    }

    public Long getId() {
        return id;
    }

    public String getWorkoutName() {
        return workoutName;
    }

    public void setWorkoutName(String workoutName) {
        this.workoutName = workoutName;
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

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public String getEquipmentNeeded() {
        return equipmentNeeded;
    }

    public void setEquipmentNeeded(String equipmentNeeded) {
        this.equipmentNeeded = equipmentNeeded;
    }
}
