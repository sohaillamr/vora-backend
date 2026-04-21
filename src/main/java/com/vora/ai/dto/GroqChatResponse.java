package com.vora.ai.dto;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
public record GroqChatResponse(List<Choice> choices) {
    public record Choice(Message message) {}
}