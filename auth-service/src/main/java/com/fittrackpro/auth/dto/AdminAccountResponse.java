package com.fittrackpro.auth.dto;

import com.fittrackpro.auth.entity.Role;

public class AdminAccountResponse {

    private Long id;
    private String name;
    private String email;
    private Role role;
    private String trainerCode;
    private String gymName;
    private String gymCode;
    private Integer experienceYears;
    private String specialization;
    private Double rating;

    public AdminAccountResponse(Long id, String name, String email, Role role, String trainerCode) {
        this(id, name, email, role, trainerCode, null, null);
    }

    public AdminAccountResponse(Long id, String name, String email, Role role, String trainerCode,
                                String gymName, String gymCode) {
        this(id, name, email, role, trainerCode, gymName, gymCode, null, null, null);
    }

    public AdminAccountResponse(Long id, String name, String email, Role role, String trainerCode,
                                String gymName, String gymCode, Integer experienceYears,
                                String specialization, Double rating) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.trainerCode = trainerCode;
        this.gymName = gymName;
        this.gymCode = gymCode;
        this.experienceYears = experienceYears;
        this.specialization = specialization;
        this.rating = rating;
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

    public Role getRole() {
        return role;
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

    public Integer getExperienceYears() {
        return experienceYears;
    }

    public String getSpecialization() {
        return specialization;
    }

    public Double getRating() {
        return rating;
    }
}
