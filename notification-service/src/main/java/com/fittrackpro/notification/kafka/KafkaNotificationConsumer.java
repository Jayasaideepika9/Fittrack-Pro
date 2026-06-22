package com.fittrackpro.notification.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fittrackpro.notification.dto.NotificationRequest;
import com.fittrackpro.notification.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "fittrack.notifications.kafka.enabled", havingValue = "true")
public class KafkaNotificationConsumer {

    private static final Logger LOGGER = LoggerFactory.getLogger(KafkaNotificationConsumer.class);

    private final ObjectMapper objectMapper;
    private final NotificationService notificationService;

    public KafkaNotificationConsumer(ObjectMapper objectMapper, NotificationService notificationService) {
        this.objectMapper = objectMapper;
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = "${fittrack.notifications.topic:fittrack.notifications}",
            groupId = "${spring.kafka.consumer.group-id:notification-service}")
    public void consume(String payload) {
        try {
            NotificationRequest request = objectMapper.readValue(payload, NotificationRequest.class);
            notificationService.create(request);
            LOGGER.info("Consumed Kafka notification event for user {}", request.getUserId());
        } catch (JsonProcessingException ex) {
            LOGGER.warn("Ignored malformed Kafka notification payload: {}", payload, ex);
        }
    }
}
