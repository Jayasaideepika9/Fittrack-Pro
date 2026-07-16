package com.fittrackpro.auth.dto;

public class GymResponse {

    private String gymName;
    private String gymCode;
    private String address;
    private String contact;
    private String description;
    private String facilities;
    private Boolean active;

    public GymResponse(String gymName, String gymCode) {
        this(gymName, gymCode, null, null, null, null, true);
    }

    public GymResponse(String gymName, String gymCode, String address, String contact,
                       String description, String facilities, Boolean active) {
        this.gymName = gymName;
        this.gymCode = gymCode;
        this.address = address;
        this.contact = contact;
        this.description = description;
        this.facilities = facilities;
        this.active = active;
    }

    public String getGymName() {
        return gymName;
    }

    public String getGymCode() {
        return gymCode;
    }

    public String getAddress() {
        return address;
    }

    public String getContact() {
        return contact;
    }

    public String getDescription() {
        return description;
    }

    public String getFacilities() {
        return facilities;
    }

    public Boolean getActive() {
        return active;
    }
}
