package com.fittrackpro.gateway.chatbot;

import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/chatbot")
public class ChatbotController {

    private final ChatbotService chatbotService;

    public ChatbotController(ChatbotService chatbotService) {
        this.chatbotService = chatbotService;
    }

    @PostMapping("/message")
    public ChatbotResponse message(@Valid @RequestBody ChatbotRequest request,
                                   @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader) {
        return chatbotService.answer(request, authorizationHeader);
    }
}
