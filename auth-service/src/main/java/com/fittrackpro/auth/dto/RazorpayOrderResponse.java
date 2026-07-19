package com.fittrackpro.auth.dto;

public class RazorpayOrderResponse {

    private String orderId;
    private Integer amount;
    private String currency;
    private Long membershipPlanId;
    private String upiId;
    private String payeeName;
    private String upiPaymentUri;
    private String qrImageUrl;

    public RazorpayOrderResponse(String orderId, Integer amount, String currency, Long membershipPlanId,
                                 String upiId, String payeeName, String upiPaymentUri, String qrImageUrl) {
        this.orderId = orderId;
        this.amount = amount;
        this.currency = currency;
        this.membershipPlanId = membershipPlanId;
        this.upiId = upiId;
        this.payeeName = payeeName;
        this.upiPaymentUri = upiPaymentUri;
        this.qrImageUrl = qrImageUrl;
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

    public String getUpiId() {
        return upiId;
    }

    public String getPayeeName() {
        return payeeName;
    }

    public String getUpiPaymentUri() {
        return upiPaymentUri;
    }

    public String getQrImageUrl() {
        return qrImageUrl;
    }
}
