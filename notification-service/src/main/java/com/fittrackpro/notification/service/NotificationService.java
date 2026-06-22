package com.fittrackpro.notification.service;

import com.fittrackpro.notification.dto.NotificationRequest;
import com.fittrackpro.notification.dto.NotificationResponse;
import com.fittrackpro.notification.dto.PasswordResetEmailRequest;
import com.fittrackpro.notification.dto.SupportEmailRequest;
import com.fittrackpro.notification.dto.SupportQueryResponse;
import com.fittrackpro.notification.entity.NotificationMessage;
import com.fittrackpro.notification.entity.SupportQuery;
import com.fittrackpro.notification.repository.NotificationRepository;
import com.fittrackpro.notification.repository.SupportQueryRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationService.class);
    private static final int EMAIL_MAX_ATTEMPTS = 3;

    private final NotificationRepository notificationRepository;
    private final SupportQueryRepository supportQueryRepository;
    private final EmailService emailService;

    public NotificationService(NotificationRepository notificationRepository,
                               SupportQueryRepository supportQueryRepository,
                               EmailService emailService) {
        this.notificationRepository = notificationRepository;
        this.supportQueryRepository = supportQueryRepository;
        this.emailService = emailService;
    }

    public NotificationResponse create(NotificationRequest request) {
        NotificationMessage message = new NotificationMessage();
        message.setUserId(request.getUserId());
        message.setTitle(request.getTitle());
        message.setMessage(request.getMessage());
        message.setType(request.getType() != null ? request.getType() : "GENERAL");
        message.setRead(false);
        message.setCreatedAt(LocalDateTime.now());
        return toResponse(notificationRepository.save(message));
    }

    public List<NotificationResponse> getUserNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId).stream().map(this::toResponse).toList();
    }

    public NotificationResponse markAsRead(Long id) {
        NotificationMessage message = notificationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found"));
        message.setRead(true);
        return toResponse(notificationRepository.save(message));
    }

    public void sendSupportEmail(SupportEmailRequest request) {
        SupportQuery query = new SupportQuery();
        query.setName(request.getName());
        query.setEmail(request.getEmail());
        query.setSubject(request.getSubject());
        query.setMessage(request.getMessage());
        query.setStatus("OPEN");
        query.setCreatedAt(LocalDateTime.now());
        supportQueryRepository.save(query);
        sendEmailWithRetry("support email for " + request.getEmail(), () -> emailService.sendSupportEmail(request));
    }

    public void sendPasswordResetEmail(PasswordResetEmailRequest request) {
        sendEmailWithRetry("password reset email for " + request.getEmail(),
                () -> emailService.sendPasswordResetEmail(request));
    }

    private void sendEmailWithRetry(String description, Runnable emailSender) {
        MailException lastFailure = null;
        for (int attempt = 1; attempt <= EMAIL_MAX_ATTEMPTS; attempt++) {
            try {
                emailSender.run();
                if (attempt > 1) {
                    LOGGER.info("Sent {} on retry attempt {}", description, attempt);
                }
                return;
            } catch (MailException ex) {
                lastFailure = ex;
                LOGGER.warn("Failed to send {} on attempt {}", description, attempt, ex);
            }
        }
        throw lastFailure;
    }

    private NotificationResponse toResponse(NotificationMessage message) {
        return new NotificationResponse(
                message.getId(),
                message.getUserId(),
                message.getTitle(),
                message.getMessage(),
                message.getType(),
                message.getRead(),
                message.getCreatedAt()
        );
    }

    public List<SupportQueryResponse> getSupportQueries() {
        return supportQueryRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toResponse).toList();
    }

    public SupportQueryResponse resolveSupportQuery(Long id) {
        SupportQuery query = supportQueryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Support query not found"));
        query.setStatus("RESOLVED");
        query.setResolvedAt(LocalDateTime.now());
        return toResponse(supportQueryRepository.save(query));
    }

    private SupportQueryResponse toResponse(SupportQuery query) {
        return new SupportQueryResponse(
                query.getId(),
                query.getName(),
                query.getEmail(),
                query.getSubject(),
                query.getMessage(),
                query.getStatus(),
                query.getCreatedAt(),
                query.getResolvedAt()
        );
    }
}
