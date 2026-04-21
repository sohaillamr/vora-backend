package com.vora.ai.strategy;
import com.vora.domain.BaseNote;
import com.vora.client.GroqClientManager;
public interface AiProcessingStrategy {
    String strategyName();
    BaseNote process(BaseNote note, GroqClientManager client) throws AiProcessingException;
}