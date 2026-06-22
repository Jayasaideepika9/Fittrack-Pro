package com.fittrackpro.diet.dto;

import java.time.LocalDate;

public class DietPlanResponse {

    private Long id;
    private Long trainerId;
    private Long userId;
    private String planName;
    private String description;
    private Integer targetCalories;
    private LocalDate assignedDate;

    public DietPlanResponse() {
        // Required by framework serialization or persistence.
    }

    public DietPlanResponse(Long id, Long trainerId, Long userId, String planName, String description,
                            Integer targetCalories, LocalDate assignedDate) {
        this.id = id;
        this.trainerId = trainerId;
        this.userId = userId;
        this.planName = planName;
        this.description = description;
        this.targetCalories = targetCalories;
        this.assignedDate = assignedDate;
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

    public String getPlanName() {
        return planName;
    }

    public String getDescription() {
        return description;
    }

    public Integer getTargetCalories() {
        return targetCalories;
    }

    public LocalDate getAssignedDate() {
        return assignedDate;
    }
}
