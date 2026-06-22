package com.fittrackpro.workout.dto;

public class NotificationRequest {

    private Long userId;
    private String title;
    private String message;
    private String type;

    public NotificationRequest(Long userId, String title, String message, String type) {
        this.userId = userId;
        this.title = title;
        this.message = message;
        this.type = type;
    }

    public Long getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public String getType() {
        return type;
    }
}
