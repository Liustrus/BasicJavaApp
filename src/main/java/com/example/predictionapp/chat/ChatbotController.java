package com.example.predictionapp.chat;

import com.example.predictionapp.auth.UserRepository;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/chatbot")
@RequiredArgsConstructor
public class ChatbotController {

    private final ChatbotService chatbotService;
    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;

    @GetMapping("/ask")
    public ResponseEntity<ChatbotResponse> ask(@RequestParam String question, Principal principal) {
        Map<String, Double> scores = chatbotService.categorize(question);
        String bestCategory = scores.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("unknown");

        var user = userRepository.findByUsername(principal.getName()).orElseThrow();

        chatMessageRepository.save(ChatMessage.builder()
                .question(question)
                .category(bestCategory)
                .createdAt(LocalDateTime.now())
                .user(user)
                .build());

        return ResponseEntity.ok(new ChatbotResponse(bestCategory, scores));
    }

    @Data
    @AllArgsConstructor
    public static class ChatbotResponse {
        private String category;
        private Map<String, Double> allCategories;
    }
}
