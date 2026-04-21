package com.vora.ai.strategy;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.vora.ai.dto.*;
import com.vora.client.GroqClientManager;
import com.vora.domain.BaseNote;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class TaskExtractionStrategy implements AiProcessingStrategy {
    private final ObjectMapper mapper = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    
    @Override public String strategyName() { return "TaskExtractionStrategy"; }
    
    @Override public BaseNote process(BaseNote note, GroqClientManager client) throws AiProcessingException {
        try {
            String prompt = "Extract tasks from the following text and return them as a comma-separated list:\n" + note.getRawContent();
            GroqChatRequest req = new GroqChatRequest(List.of(new Message("user", prompt)));
            String reqJson = mapper.writeValueAsString(req);
            String resJson = client.postToGroq("/chat/completions", reqJson);
            GroqChatResponse res = mapper.readValue(resJson, GroqChatResponse.class);
            String extractedTasks = res.choices().get(0).message().content().trim();
            if (note.getProcessedSummary() == null) note.setProcessedSummary("");
            note.setProcessedSummary(note.getProcessedSummary() + "\nTasks: " + extractedTasks);
            return note;
        } catch (Exception e) {
            throw new AiProcessingException("Failed in TaskExtractionStrategy. Raw Error: " + e.getMessage(), e);
        }
    }
}