package com.fittrackpro.auth.dto;

import java.time.LocalDate;

public class MembershipStatusResponse {

    private Long userId;
    private Boolean gymMember;
    private Boolean active;
    private String status;
    private String gymName;
    private String gymCode;
    private String trainerName;
    private String membershipPlanName;
    private LocalDate startDate;
    private LocalDate expiryDate;

    @SuppressWarnings("java:S107")
    public MembershipStatusResponse(Long userId, Boolean gymMember, Boolean active, String status,
                                    String gymName, String gymCode, String trainerName,
                                    String membershipPlanName, LocalDate startDate, LocalDate expiryDate) {
        this.userId = userId;
        this.gymMember = gymMember;
        this.active = active;
        this.status = status;
        this.gymName = gymName;
        this.gymCode = gymCode;
        this.trainerName = trainerName;
        this.membershipPlanName = membershipPlanName;
        this.startDate = startDate;
        this.expiryDate = expiryDate;
    }

    public Long getUserId() {
        return userId;
    }

    public Boolean getGymMember() {
        return gymMember;
    }

    public Boolean getActive() {
        return active;
    }

    public String getStatus() {
        return status;
    }

    public String getGymName() {
        return gymName;
    }

    public String getGymCode() {
        return gymCode;
    }

    public String getTrainerName() {
        return trainerName;
    }

    public String getMembershipPlanName() {
        return membershipPlanName;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }
}
