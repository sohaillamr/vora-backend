package com.vora.ai;
import com.vora.ai.strategy.AiProcessingStrategy;
import com.vora.client.GroqClientManager;
import com.vora.domain.BaseNote;
import com.vora.domain.NoteStatus;
import com.vora.repository.NoteRepository;
import com.vora.websocket.NoteStatusWebSocketHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class StrategyOrchestrator {
    private final List<AiProcessingStrategy> strategies;
    private final NoteRepository repository;
    private final NoteStatusWebSocketHandler webSocketHandler;

    @Async("voraTaskExecutor")
    public void orchestrate(BaseNote note, GroqClientManager client) {
        try {
            note.setStatus(NoteStatus.PROCESSING);
            repository.save(note);
            
            for (AiProcessingStrategy strategy : strategies) {
                note = strategy.process(note, client);
            }
            note.setStatus(NoteStatus.DONE);
            repository.save(note);
            
            String summarySafe = note.getProcessedSummary() != null ? note.getProcessedSummary().replace("\"", "'").replace("\n", " ") : "";
            String wsMessage = String.format("{\"noteId\": \"%s\", \"status\": \"DONE\", \"summary\": \"%s\"}", note.getId(), summarySafe);
            webSocketHandler.broadcastStatus(wsMessage);
        } catch (Exception e) {
            log.error("Orchestration failed", e);
            note.setStatus(NoteStatus.FAILED);
            repository.save(note);
            webSocketHandler.broadcastStatus(String.format("{\"noteId\": \"%s\", \"status\": \"FAILED\"}", note.getId()));
        }
    }
}