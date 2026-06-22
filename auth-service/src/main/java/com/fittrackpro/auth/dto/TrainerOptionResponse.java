package com.fittrackpro.auth.dto;

public class TrainerOptionResponse {

    private Long id;
    private String name;
    private String trainerCode;
    private String gymName;
    private String gymCode;

    public TrainerOptionResponse(Long id, String name, String trainerCode) {
        this(id, name, trainerCode, null, null);
    }

    public TrainerOptionResponse(Long id, String name, String trainerCode, String gymName, String gymCode) {
        this.id = id;
        this.name = name;
        this.trainerCode = trainerCode;
        this.gymName = gymName;
        this.gymCode = gymCode;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getTrainerCode() {
        return trainerCode;
    }

    public String getGymName() {
        return gymName;
    }

    public String getGymCode() {
        return gymCode;
    }
}
