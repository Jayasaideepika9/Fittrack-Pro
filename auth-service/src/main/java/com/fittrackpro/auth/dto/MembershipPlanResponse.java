package com.fittrackpro.auth.dto;

public class MembershipPlanResponse {

    private Long id;
    private String name;
    private Integer amount;
    private Integer durationMonths;
    private Boolean active;

    public MembershipPlanResponse(Long id, String name, Integer amount, Integer durationMonths, Boolean active) {
        this.id = id;
        this.name = name;
        this.amount = amount;
        this.durationMonths = durationMonths;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Integer getAmount() {
        return amount;
    }

    public Integer getDurationMonths() {
        return durationMonths;
    }

    public Boolean getActive() {
        return active;
    }
}
