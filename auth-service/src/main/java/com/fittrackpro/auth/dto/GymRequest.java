package com.fittrackpro.auth.dto;

import jakarta.validation.constraints.NotBlank;

public class GymRequest {

    @NotBlank
    private String gymName;

    @NotBlank
    private String gymCode;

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
