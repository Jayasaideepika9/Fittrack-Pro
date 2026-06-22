package com.fittrackpro.auth.dto;

public class UserProfileCreateRequest {

    private Long id;
    private String name;
    private String email;
    private Long trainerId;
    private String trainerCode;
    private String trainerName;
    private Boolean personalUse;
    private Integer age;
    private Double height;
    private Double weight;
    private String fitnessGoal;
    private String gymName;
    private String gymCode;

    public UserProfileCreateRequest() {
        // Required by framework serialization or persistence.
    }

    public UserProfileCreateRequest(Long id, String name, String email) {
        this(id, name, email, null, null, null, true, null, null, null, null, null, null);
    }

    @SuppressWarnings("java:S107")
    public UserProfileCreateRequest(Long id, String name, String email, Long trainerId,
                                    String trainerCode, String trainerName, Boolean personalUse,
                                    Integer age, Double height, Double weight, String fitnessGoal,
                                    String gymName, String gymCode) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.trainerId = trainerId;
        this.trainerCode = trainerCode;
        this.trainerName = trainerName;
        this.personalUse = personalUse;
        this.age = age;
        this.height = height;
        this.weight = weight;
        this.fitnessGoal = fitnessGoal;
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

    public Long getTrainerId() {
        return trainerId;
    }

    public String getTrainerCode() {
        return trainerCode;
    }

    public String getTrainerName() {
        return trainerName;
    }

    public Boolean getPersonalUse() {
        return personalUse;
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

    public String getGymName() {
        return gymName;
    }

    public String getGymCode() {
        return gymCode;
    }
}
