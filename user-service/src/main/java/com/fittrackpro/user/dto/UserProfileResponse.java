package com.fittrackpro.user.dto;

public class UserProfileResponse {

    private Long id;
    private String name;
    private String email;
    private Integer age;
    private Double height;
    private Double weight;
    private String fitnessGoal;
    private Double bmi;
    private String bmiCategory;
    private Long assignedTrainerId;
    private String assignedTrainerCode;
    private String assignedTrainerName;
    private Boolean personalUse;
    private String gymName;
    private String gymCode;

    public UserProfileResponse() {
        // Required by framework serialization or persistence.
    }

    @SuppressWarnings("java:S107")
    public UserProfileResponse(Long id, String name, String email, Integer age, Double height, Double weight,
                               String fitnessGoal, Double bmi, String bmiCategory) {
        this(id, name, email, age, height, weight, fitnessGoal, bmi, bmiCategory, null, null, null, true, null, null);
    }

    @SuppressWarnings("java:S107")
    public UserProfileResponse(Long id, String name, String email, Integer age, Double height, Double weight,
                               String fitnessGoal, Double bmi, String bmiCategory, Long assignedTrainerId,
                               String assignedTrainerCode, String assignedTrainerName, Boolean personalUse,
                               String gymName, String gymCode) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.age = age;
        this.height = height;
        this.weight = weight;
        this.fitnessGoal = fitnessGoal;
        this.bmi = bmi;
        this.bmiCategory = bmiCategory;
        this.assignedTrainerId = assignedTrainerId;
        this.assignedTrainerCode = assignedTrainerCode;
        this.assignedTrainerName = assignedTrainerName;
        this.personalUse = personalUse;
        this.gymName = gymName;
        this.gymCode = gymCode;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public Integer getAge() {
        return age;
    }

    public Double getHeight() {
        return height;
    }

    public Double getWeight() {
        return weight;
    }

    public String getFitnessGoal() {
        return fitnessGoal;
    }

    public Double getBmi() {
        return bmi;
    }

    public String getBmiCategory() {
        return bmiCategory;
    }

    public Long getAssignedTrainerId() {
        return assignedTrainerId;
    }

    public String getAssignedTrainerCode() {
        return assignedTrainerCode;
    }

    public String getAssignedTrainerName() {
        return assignedTrainerName;
    }

    public Boolean getPersonalUse() {
        return personalUse;
    }

    public String getGymName() {
        return gymName;
    }

    public String getGymCode() {
        return gymCode;
    }
}
