package com.fittrackpro.auth.dto;

public class PasswordResetEmailRequest {

    private String email;
    private String name;
    private String resetCode;

    public PasswordResetEmailRequest() {
        // Required by framework serialization or persistence.
    }

    public PasswordResetEmailRequest(String email, String name, String resetCode) {
        this.email = email;
        this.name = name;
        this.resetCode = resetCode;
    }

    public String getEmail() {
        return email;
    }

    public String getName() {
        return name;
    }

    public String getResetCode() {
        return resetCode;
    }
}
