package com.fittrackpro.gateway.chatbot;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class ChatbotService {

    public ChatbotResponse answer(ChatbotRequest request) {
        String message = request.getMessage().toLowerCase(Locale.ROOT);
        String answer;
        List<String> suggestions;

        if (message.contains("trainer") || message.contains("code")) {
            answer = "Trainer users can share the trainer code shown in Trainer Center. During user registration, choose Join under a trainer, select the gym first, then choose a trainer from that gym.";
            suggestions = List.of("Open Trainer Center", "Check assigned members", "Assign workout plan");
        } else if (message.contains("password") || message.contains("otp") || message.contains("reset")) {
            answer = "Use Forgot Password on the login screen. FitTrack Pro emails a time-limited OTP and stores only a BCrypt hash of that OTP.";
            suggestions = List.of("Send reset OTP", "Enter OTP and new password", "Try login again");
        } else if (message.contains("diet") || message.contains("protein") || message.contains("calorie")) {
            answer = "Diet Log can look up nutrition values, save calories and protein, and feed the daily and weekly analytics dashboard.";
            suggestions = List.of("Open Diet Log", "Lookup nutrition", "Review weekly trend");
        } else if (message.contains("workout") || message.contains("complete")) {
            answer = "Trainers assign workouts to users. Users mark assigned workouts complete, and progress analytics counts completions by day.";
            suggestions = List.of("Open Workout Log", "Assign workout", "Mark complete");
        } else if (message.contains("notification") || message.contains("email")) {
            answer = "Notifications appear in-app for profile, workout, diet, and progress events. SMTP email is used for support and password reset messages.";
            suggestions = List.of("Open Notifications", "Mark notification read", "Send support email");
        } else {
            answer = "I can help with FitTrack Pro navigation, trainer workflows, password reset OTPs, diet tracking, workout completion, and notifications.";
            suggestions = List.of("How do I reset password?", "How does trainer code work?", "How are calories tracked?");
        }

        return new ChatbotResponse(answer, suggestions, LocalDateTime.now());
    }
}
