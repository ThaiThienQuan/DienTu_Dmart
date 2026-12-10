package com.dmart.dmart.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.dmart.dmart.dto.ChatbotRequest;
import com.dmart.dmart.service.ChatbotService;

@RestController
@RequestMapping("/api/chatbot")
public class ChatbotController {
    private final ChatbotService chatbotService;

    public ChatbotController(ChatbotService chatbotService) {
        this.chatbotService = chatbotService;
    }

    @PostMapping("/ask")
    public ChatbotService.Reply ask(@RequestBody ChatbotRequest request,
            Authentication authentication) {
        return chatbotService.ask(request.message(), authentication);
    }
}
