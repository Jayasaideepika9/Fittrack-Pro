package com.fittrackpro.notification.service;

import com.fittrackpro.notification.dto.PasswordResetEmailRequest;
import com.fittrackpro.notification.dto.SupportEmailRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final String supportRecipient;
    private final String fromAddress;

    public EmailService(JavaMailSender mailSender,
                        @Value("${support.email.to}") String supportRecipient,
                        @Value("${spring.mail.username:}") String fromAddress) {
        this.mailSender = mailSender;
        this.supportRecipient = supportRecipient;
        this.fromAddress = fromAddress;
    }

    public void sendSupportEmail(SupportEmailRequest request) {
        SimpleMailMessage message = new SimpleMailMessage();
        if (!fromAddress.isBlank()) {
            message.setFrom(fromAddress);
        }
        message.setTo(supportRecipient);
        message.setReplyTo(request.getEmail());
        message.setSubject("[FitTrack Pro Support] " + request.getSubject());
        message.setText("""
                Support request from FitTrack Pro

                Name: %s
                Email: %s

                Issue:
                %s

                Expected response window: within 2 business days.
                """.formatted(request.getName(), request.getEmail(), request.getMessage()));
        mailSender.send(message);
    }

    public void sendPasswordResetEmail(PasswordResetEmailRequest request) {
        SimpleMailMessage message = new SimpleMailMessage();
        if (!fromAddress.isBlank()) {
            message.setFrom(fromAddress);
        }
        message.setTo(request.getEmail());
        message.setSubject("FitTrack Pro password reset code");
        message.setText("""
                Hi %s,

                Your FitTrack Pro password reset code is: %s

                This code expires in 20 minutes.
                If you did not request a password reset, you can ignore this email.
                """.formatted(request.getName(), request.getResetCode()));
        mailSender.send(message);
    }
}
