package com.fittrackpro.auth.dto;

public class RazorpayOrderResponse {

    private String orderId;
    private Integer amount;
    private String currency;
    private Long membershipPlanId;

    public RazorpayOrderResponse(String orderId, Integer amount, String currency, Long membershipPlanId) {
        this.orderId = orderId;
        this.amount = amount;
        this.currency = currency;
        this.membershipPlanId = membershipPlanId;
    }

    public String getOrderId() {
        return orderId;
    }

    public Integer getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public Long getMembershipPlanId() {
        return membershipPlanId;
    }
}
