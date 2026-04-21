package com.vora.ai.strategy;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.vora.ai.dto.*;
import com.vora.client.GroqClientManager;
import com.vora.domain.BaseNote;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class AutoCategorizationStrategy implements AiProcessingStrategy {
    private final ObjectMapper mapper = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    
    @Override public String strategyName() { return "AutoCategorizationStrategy"; }
    
    @Override public BaseNote process(BaseNote note, GroqClientManager client) throws AiProcessingException {
        try {
            String prompt = "Categorize the following text into a single word category:\n" + note.getRawContent();
            GroqChatRequest req = new GroqChatRequest(List.of(new Message("user", prompt)));
            String reqJson = mapper.writeValueAsString(req);
            String resJson = client.postToGroq("/chat/completions", reqJson);
            GroqChatResponse res = mapper.readValue(resJson, GroqChatResponse.class);
            String category = res.choices().get(0).message().content().trim();
            note.setCategory(category);
            return note;
        } catch (Exception e) {
            throw new AiProcessingException("Failed in AutoCategorizationStrategy. Raw Error: " + e.getMessage(), e);
        }
    }
}