package com.fittrackpro.auth.dto;

public class GymResponse {

    private String gymName;
    private String gymCode;

    public GymResponse(String gymName, String gymCode) {
        this.gymName = gymName;
        this.gymCode = gymCode;
    }

    public String getGymName() {
        return gymName;
    }

    public String getGymCode() {
        return gymCode;
    }
}
