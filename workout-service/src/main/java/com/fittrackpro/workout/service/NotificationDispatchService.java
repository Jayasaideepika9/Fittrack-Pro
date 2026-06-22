package com.fittrackpro.workout.service;

import com.fittrackpro.workout.client.NotificationClient;
import com.fittrackpro.workout.dto.NotificationRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class NotificationDispatchService {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationDispatchService.class);

    private final NotificationClient notificationClient;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final boolean kafkaEnabled;
    private final String notificationTopic;

    public NotificationDispatchService(NotificationClient notificationClient,
                                       KafkaTemplate<String, String> kafkaTemplate,
                                       ObjectMapper objectMapper,
                                       @Value("${fittrack.notifications.kafka.enabled:false}") boolean kafkaEnabled,
                                       @Value("${fittrack.notifications.topic:fittrack.notifications}") String notificationTopic) {
        this.notificationClient = notificationClient;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.kafkaEnabled = kafkaEnabled;
        this.notificationTopic = notificationTopic;
    }

    public void notifyUser(Long userId, String title, String message, String type) {
        NotificationRequest request = new NotificationRequest(userId, title, message, type);
        if (kafkaEnabled && publishNotification(request)) {
            return;
        }
        try {
            notificationClient.createNotification(request);
        } catch (RuntimeException ex) {
            LOGGER.warn("Notification dispatch failed for user {}", userId, ex);
        }
    }

    private boolean publishNotification(NotificationRequest request) {
        try {
            kafkaTemplate.send(notificationTopic, String.valueOf(request.getUserId()),
                    objectMapper.writeValueAsString(request)).get(2, TimeUnit.SECONDS);
            LOGGER.info("Published notification event for user {} to Kafka topic {}", request.getUserId(),
                    notificationTopic);
            return true;
        } catch (JsonProcessingException ex) {
            LOGGER.warn("Could not serialize notification event for user {}", request.getUserId(), ex);
            return false;
        } catch (Exception ex) {
            LOGGER.warn("Kafka notification publish failed for user {}; falling back to REST", request.getUserId(), ex);
            return false;
        }
    }
}
