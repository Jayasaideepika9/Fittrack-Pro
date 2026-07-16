package com.fittrackpro.gateway.chatbot;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class ChatbotService {

    private final WebClient.Builder webClientBuilder;

    public ChatbotService(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }

    public ChatbotResponse answer(ChatbotRequest request, String authorizationHeader) {
        String message = request.getMessage().toLowerCase(Locale.ROOT);
        Long userId = request.getUserId();
        if (userId == null) {
            return new ChatbotResponse("I need the authenticated user context before I can answer from FitTrack Pro data.",
                    List.of("Refresh dashboard", "Login again"), LocalDateTime.now());
        }

        if (message.contains("bmi")) {
            Map<String, Object> analytics = getMap("lb://PROGRESS-SERVICE/analytics/user/{userId}/daily?date={date}",
                    authorizationHeader, userId, LocalDate.now());
            return response("Your current BMI is " + value(analytics, "bmi") + " (" + value(analytics, "bmiCategory") + ").",
                    "Open Profile", "View dashboard");
        }
        if (message.contains("calorie")) {
            Map<String, Object> analytics = getMap("lb://PROGRESS-SERVICE/analytics/user/{userId}/daily?date={date}",
                    authorizationHeader, userId, LocalDate.now());
            double consumed = number(analytics.get("totalCaloriesConsumed"));
            double remaining = Math.max(0, 2000 - consumed);
            return response("You have consumed " + Math.round(consumed) + " calories today. Estimated remaining intake is "
                    + Math.round(remaining) + " calories against a 2000 calorie planning target.", "Open Diet Log", "View weekly trend");
        }
        if (message.contains("membership") || message.contains("expire")) {
            Map<String, Object> status = getMap("lb://AUTH-SERVICE/auth/membership/status/{userId}", authorizationHeader, userId);
            return response("Membership status is " + value(status, "status") + ". Expiry date: "
                    + value(status, "expiryDate") + ".", "Open Membership", "Renew plan");
        }
        if (message.contains("workout")) {
            List<Map<String, Object>> workouts = getList("lb://WORKOUT-SERVICE/workouts/user/{userId}?date={date}",
                    authorizationHeader, userId, LocalDate.now());
            long pending = workouts.stream().filter(item -> !Boolean.TRUE.equals(item.get("completed"))).count();
            return response("You have " + workouts.size() + " workout assignment(s) today, with " + pending
                    + " pending completion.", "Open Workout Log", "Mark complete");
        }
        if (message.contains("diet")) {
            List<Map<String, Object>> plans = getList("lb://DIET-SERVICE/diet/user/{userId}/plans?date={date}",
                    authorizationHeader, userId, LocalDate.now());
            return response("You have " + plans.size() + " diet plan item(s) assigned for today.",
                    "Open Diet Log", "Mark diet complete");
        }

        return response("I can answer from your FitTrack Pro data about calories, BMI, workouts, diet, and membership.",
                "What is my BMI?", "When does my membership expire?");
    }

    private ChatbotResponse response(String answer, String firstSuggestion, String secondSuggestion) {
        return new ChatbotResponse(answer, List.of(firstSuggestion, secondSuggestion), LocalDateTime.now());
    }

    private Map<String, Object> getMap(String uri, String authorizationHeader, Object... uriVariables) {
        return webClientBuilder.build().get()
                .uri(uri, uriVariables)
                .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {
                })
                .blockOptional()
                .orElseGet(Map::of);
    }

    private List<Map<String, Object>> getList(String uri, String authorizationHeader, Object... uriVariables) {
        return webClientBuilder.build().get()
                .uri(uri, uriVariables)
                .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {
                })
                .blockOptional()
                .orElseGet(List::of);
    }

    private String value(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value == null ? "unavailable" : String.valueOf(value);
    }

    private double number(Object value) {
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (RuntimeException error) {
            return 0D;
        }
    }
}
