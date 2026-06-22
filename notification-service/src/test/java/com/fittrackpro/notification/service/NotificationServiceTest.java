package com.fittrackpro.notification.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fittrackpro.notification.dto.NotificationRequest;
import com.fittrackpro.notification.dto.NotificationResponse;
import com.fittrackpro.notification.dto.PasswordResetEmailRequest;
import com.fittrackpro.notification.entity.NotificationMessage;
import com.fittrackpro.notification.repository.NotificationRepository;
import com.fittrackpro.notification.repository.SupportQueryRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private SupportQueryRepository supportQueryRepository;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void createShouldPersistUnreadNotification() {
        NotificationRequest request = new NotificationRequest(2L, "Plan updated", "A new plan was assigned.", "DIET_PLAN");
        when(notificationRepository.save(any(NotificationMessage.class))).thenAnswer(invocation -> {
            NotificationMessage message = invocation.getArgument(0);
            message.setId(1L);
            return message;
        });

        NotificationResponse response = notificationService.create(request);

        assertEquals(1L, response.getId());
        assertEquals(false, response.getRead());
        assertEquals("DIET_PLAN", response.getType());
    }

    @Test
    void markAsReadShouldUpdateNotification() {
        NotificationMessage message = new NotificationMessage();
        message.setId(5L);
        message.setUserId(2L);
        message.setTitle("Workout done");
        message.setMessage("Workout completion recorded.");
        message.setType("WORKOUT_PROGRESS");
        message.setRead(false);

        when(notificationRepository.findById(5L)).thenReturn(Optional.of(message));
        when(notificationRepository.save(any(NotificationMessage.class))).thenAnswer(invocation -> invocation.getArgument(0));

        NotificationResponse response = notificationService.markAsRead(5L);

        assertEquals(true, response.getRead());
        assertEquals(5L, response.getId());
    }

    @Test
    void sendPasswordResetEmailShouldRetryMailFailures() {
        PasswordResetEmailRequest request = new PasswordResetEmailRequest();
        request.setEmail("user@fittrackpro.com");
        request.setName("User");
        request.setResetCode("ABC123");
        doThrow(new org.springframework.mail.MailSendException("smtp down"))
                .doNothing()
                .when(emailService).sendPasswordResetEmail(request);

        notificationService.sendPasswordResetEmail(request);

        verify(emailService, org.mockito.Mockito.times(2)).sendPasswordResetEmail(request);
    }
}
