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

    public Gym() {
        // Required by framework serialization or persistence.
    }

    public Gym(String gymCode, String gymName) {
        this.gymCode = gymCode;
        this.gymName = gymName;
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
}
