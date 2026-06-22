package com.fittrackpro.gateway.chatbot;

import java.time.LocalDateTime;
import java.util.List;

public class ChatbotResponse {

    private String answer;
    private List<String> suggestions;
    private LocalDateTime answeredAt;

    public ChatbotResponse(String answer, List<String> suggestions, LocalDateTime answeredAt) {
        this.answer = answer;
        this.suggestions = suggestions;
        this.answeredAt = answeredAt;
    }

    public String getAnswer() {
        return answer;
    }

    public List<String> getSuggestions() {
        return suggestions;
    }

    public LocalDateTime getAnsweredAt() {
        return answeredAt;
    }
}
