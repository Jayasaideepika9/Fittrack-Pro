package com.fittrackpro.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class UserProfileRequest {

    @NotBlank
    private String name;

    @Email
    @NotBlank
    private String email;

    @Min(13)
    @Max(120)
    private Integer age;

    @DecimalMin("50.0")
    @DecimalMax("260.0")
    private Double height;

    @DecimalMin("20.0")
    @DecimalMax("350.0")
    private Double weight;
    private String fitnessGoal;
    private Long assignedTrainerId;
    private String assignedTrainerCode;
    private String assignedTrainerName;
    private Boolean personalUse;
    private String gymName;
    private String gymCode;

    public UserProfileRequest() {
        // Required by framework serialization or persistence.
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public Double getHeight() {
        return height;
    }

    public void setHeight(Double height) {
        this.height = height;
    }

    public Double getWeight() {
        return weight;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }

    public String getFitnessGoal() {
        return fitnessGoal;
    }

    public void setFitnessGoal(String fitnessGoal) {
        this.fitnessGoal = fitnessGoal;
    }

    public Long getAssignedTrainerId() {
        return assignedTrainerId;
    }

    public void setAssignedTrainerId(Long assignedTrainerId) {
        this.assignedTrainerId = assignedTrainerId;
    }

    public String getAssignedTrainerCode() {
        return assignedTrainerCode;
    }

    public void setAssignedTrainerCode(String assignedTrainerCode) {
        this.assignedTrainerCode = assignedTrainerCode;
    }

    public String getAssignedTrainerName() {
        return assignedTrainerName;
    }

    public void setAssignedTrainerName(String assignedTrainerName) {
        this.assignedTrainerName = assignedTrainerName;
    }

    public Boolean getPersonalUse() {
        return personalUse;
    }

    public void setPersonalUse(Boolean personalUse) {
        this.personalUse = personalUse;
    }

    public String getGymName() {
        return gymName;
    }

    public void setGymName(String gymName) {
        this.gymName = gymName;
    }

    public String getGymCode() {
        return gymCode;
    }

    public void setGymCode(String gymCode) {
        this.gymCode = gymCode;
    }
}
