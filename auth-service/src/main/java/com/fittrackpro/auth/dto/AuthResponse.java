package com.fittrackpro.auth.dto;

import com.fittrackpro.auth.entity.Role;

public class AuthResponse {

    private Long id;
    private String name;
    private String email;
    private Role role;
    private String trainerCode;
    private String gymName;
    private String gymCode;
    private Boolean trainerApproved;
    private String token;

    public AuthResponse() {
        // Required by framework serialization or persistence.
    }

    public AuthResponse(Long id, String name, String email, Role role, String token) {
        this(id, name, email, role, null, token);
    }

    public AuthResponse(Long id, String name, String email, Role role, String trainerCode, String token) {
        this(id, name, email, role, trainerCode, null, null, token);
    }

    public AuthResponse(Long id, String name, String email, Role role, String trainerCode,
                        String gymName, String gymCode, String token) {
        this(id, name, email, role, trainerCode, gymName, gymCode, true, token);
    }

    public AuthResponse(Long id, String name, String email, Role role, String trainerCode,
                        String gymName, String gymCode, Boolean trainerApproved, String token) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.trainerCode = trainerCode;
        this.gymName = gymName;
        this.gymCode = gymCode;
        this.trainerApproved = trainerApproved;
        this.token = token;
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

    public Boolean getTrainerApproved() {
        return trainerApproved;
    }

    public String getToken() {
        return token;
    }
}
