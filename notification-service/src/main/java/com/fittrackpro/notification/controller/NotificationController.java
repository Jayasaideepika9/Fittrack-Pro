package com.fittrackpro.notification.controller;

import com.fittrackpro.notification.dto.NotificationRequest;
import com.fittrackpro.notification.dto.NotificationResponse;
import com.fittrackpro.notification.dto.PasswordResetEmailRequest;
import com.fittrackpro.notification.dto.SupportEmailRequest;
import com.fittrackpro.notification.dto.MessageResponse;
import com.fittrackpro.notification.dto.SupportQueryResponse;
import com.fittrackpro.notification.service.NotificationService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NotificationResponse create(@Valid @RequestBody NotificationRequest request) {
        return notificationService.create(request);
    }

    @PostMapping("/email/support")
    public MessageResponse sendSupportEmail(@Valid @RequestBody SupportEmailRequest request) {
        notificationService.sendSupportEmail(request);
        return new MessageResponse("Support request received. Expect a reply within 2 business days.");
    }

    @GetMapping("/support-queries")
    @PreAuthorize("hasRole('ADMIN')")
    public List<SupportQueryResponse> getSupportQueries() {
        return notificationService.getSupportQueries();
    }

    @PutMapping("/support-queries/{id}/resolve")
    @PreAuthorize("hasRole('ADMIN')")
    public SupportQueryResponse resolveSupportQuery(@PathVariable Long id) {
        return notificationService.resolveSupportQuery(id);
    }

    @PostMapping("/email/password-reset")
    public MessageResponse sendPasswordResetEmail(@Valid @RequestBody PasswordResetEmailRequest request) {
        notificationService.sendPasswordResetEmail(request);
        return new MessageResponse("Password reset email sent.");
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('USER', 'TRAINER')")
    public List<NotificationResponse> getUserNotifications(@PathVariable Long userId) {
        return notificationService.getUserNotifications(userId);
    }

    @PutMapping("/{id}/read")
    @PreAuthorize("hasAnyRole('USER', 'TRAINER')")
    public NotificationResponse markAsRead(@PathVariable Long id) {
        return notificationService.markAsRead(id);
    }
}
