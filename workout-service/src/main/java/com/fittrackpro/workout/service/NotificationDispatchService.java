package com.fittrackpro.workout.service;

import com.fittrackpro.workout.client.NotificationClient;
import com.fittrackpro.workout.dto.NotificationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationDispatchService {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationDispatchService.class);

    private final NotificationClient notificationClient;

    public NotificationDispatchService(NotificationClient notificationClient) {
        this.notificationClient = notificationClient;
    }

    public void notifyUser(Long userId, String title, String message, String type) {
        NotificationRequest request = new NotificationRequest(userId, title, message, type);
        try {
            notificationClient.createNotification(request);
        } catch (RuntimeException ex) {
            LOGGER.warn("Notification dispatch failed for user {}", userId, ex);
        }
    }
}
