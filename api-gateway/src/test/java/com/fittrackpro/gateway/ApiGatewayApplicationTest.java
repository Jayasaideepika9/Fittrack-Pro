package com.fittrackpro.gateway;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fittrackpro.gateway.chatbot.ChatbotRequest;
import com.fittrackpro.gateway.chatbot.ChatbotService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ApiGatewayApplicationTest {

    @Test
    void contextLoads() {
    }

    @Test
    void chatbotShouldAnswerTrainerCodeQuestions() {
        ChatbotRequest request = new ChatbotRequest();
        request.setMessage("How does trainer code work?");

        assertTrue(new ChatbotService(org.springframework.web.reactive.function.client.WebClient.builder())
                .answer(request, "Bearer test-token").getAnswer().contains("authenticated user context"));
    }
}
