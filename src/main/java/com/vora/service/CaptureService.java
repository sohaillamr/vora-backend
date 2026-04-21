package com.vora.service;
import com.vora.ai.StrategyOrchestrator;
import com.vora.client.GroqClientManager;
import com.vora.domain.BaseNote;
import com.vora.dto.NoteRequest;
import com.vora.dto.NoteResponse;
import com.vora.repository.NoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CaptureService {
    private final NoteService noteService;
    private final StrategyOrchestrator orchestrator;
    private final NoteRepository noteRepository;

    public NoteResponse captureAndProcess(NoteRequest request) {
        NoteResponse response = noteService.createNote(request);
        BaseNote note = noteRepository.findById(response.id()).orElseThrow();
        orchestrator.orchestrate(note, GroqClientManager.getInstance());
        return response;
    }
}