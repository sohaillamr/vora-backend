package com.vora.ai.strategy;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.vora.ai.dto.*;
import com.vora.client.GroqClientManager;
import com.vora.domain.BaseNote;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class SummarizationStrategy implements AiProcessingStrategy {
    private final ObjectMapper mapper = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    
    @Override public String strategyName() { return "SummarizationStrategy"; }
    
    @Override public BaseNote process(BaseNote note, GroqClientManager client) throws AiProcessingException {
        try {
            String prompt = "Summarize the following text briefly:\n" + note.getRawContent();
            GroqChatRequest req = new GroqChatRequest(List.of(new Message("user", prompt)));
            String reqJson = mapper.writeValueAsString(req);
            String resJson = client.postToGroq("/chat/completions", reqJson);
            GroqChatResponse res = mapper.readValue(resJson, GroqChatResponse.class);
            String summary = res.choices().get(0).message().content().trim();
            if (note.getProcessedSummary() == null) note.setProcessedSummary("Summary: " + summary);
            else note.setProcessedSummary("Summary: " + summary + "\n" + note.getProcessedSummary());
            return note;
        } catch (Exception e) {
            throw new AiProcessingException("Failed in SummarizationStrategy. Raw Error: " + e.getMessage(), e);
        }
    }
}