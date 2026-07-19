package com.fittrackpro.auth.dto;

import com.fittrackpro.auth.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class AdminAccountRequest {

    @NotBlank
    private String name;

    @Email
    @NotBlank
    private String email;

    private String password;

    @NotNull
    private Role role;

    private String gymCode;

    private Integer experienceYears;

    private String specialization;

    private Double rating;

    private Boolean trainerApproved;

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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getGymCode() {
        return gymCode;
    }

    public void setGymCode(String gymCode) {
        this.gymCode = gymCode;
    }

    public Integer getExperienceYears() {
        return experienceYears;
    }

    public void setExperienceYears(Integer experienceYears) {
        this.experienceYears = experienceYears;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public Boolean getTrainerApproved() {
        return trainerApproved;
    }

    public void setTrainerApproved(Boolean trainerApproved) {
        this.trainerApproved = trainerApproved;
    }
}
