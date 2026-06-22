package com.fittrackpro.auth.client;

import com.fittrackpro.auth.dto.PasswordResetEmailRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "notification-service")
public interface NotificationEmailClient {

    @PostMapping("/notifications/email/password-reset")
    void sendPasswordResetEmail(@RequestBody PasswordResetEmailRequest request);
}
