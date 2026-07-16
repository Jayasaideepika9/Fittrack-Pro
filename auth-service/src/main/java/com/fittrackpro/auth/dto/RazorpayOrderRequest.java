package com.fittrackpro.auth.dto;

import jakarta.validation.constraints.NotNull;

public class RazorpayOrderRequest {

    @NotNull
    private Long userId;

    @NotNull
    private Long membershipPlanId;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getMembershipPlanId() {
        return membershipPlanId;
    }

    public void setMembershipPlanId(Long membershipPlanId) {
        this.membershipPlanId = membershipPlanId;
    }
}
