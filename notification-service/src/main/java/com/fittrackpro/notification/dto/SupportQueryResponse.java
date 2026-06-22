package com.fittrackpro.notification.dto;

import java.time.LocalDateTime;

public class SupportQueryResponse {

    private final Long id;
    private final String name;
    private final String email;
    private final String subject;
    private final String message;
    private final String status;
    private final LocalDateTime createdAt;
    private final LocalDateTime resolvedAt;

    public SupportQueryResponse(Long id, String name, String email, String subject, String message,
                                String status, LocalDateTime createdAt, LocalDateTime resolvedAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.subject = subject;
        this.message = message;
        this.status = status;
        this.createdAt = createdAt;
        this.resolvedAt = resolvedAt;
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

    public String getSubject() {
        return subject;
    }

    public String getMessage() {
        return message;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }
}
