package com.fittrackpro.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "gyms")
public class Gym {

    @Id
    private String gymCode;

    @Column(nullable = false)
    private String gymName;

    private String address;
    private String contact;
    private String description;
    private String facilities;
    private Boolean active = true;

    public Gym() {
        // Required by framework serialization or persistence.
    }

    public Gym(String gymCode, String gymName) {
        this.gymCode = gymCode;
        this.gymName = gymName;
        this.active = true;
    }

    public String getGymCode() {
        return gymCode;
    }

    public void setGymCode(String gymCode) {
        this.gymCode = gymCode;
    }

    public String getGymName() {
        return gymName;
    }

    public void setGymName(String gymName) {
        this.gymName = gymName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getFacilities() {
        return facilities;
    }

    public void setFacilities(String facilities) {
        this.facilities = facilities;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
