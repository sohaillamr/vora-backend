package com.vora.ai.dto;
import java.util.List;
public record GroqChatRequest(String model, List<Message> messages, Double temperature, Integer max_tokens) {
    public GroqChatRequest(List<Message> messages) {
        this("llama3-8b-8192", messages, 0.3, 256);
    }
}