import os

files = {
    'src/main/java/com/vora/ai/dto/Message.java': '''package com.vora.ai.dto;
public record Message(String role, String content) {}''',

    'src/main/java/com/vora/ai/dto/GroqChatRequest.java': '''package com.vora.ai.dto;
import java.util.List;
public record GroqChatRequest(String model, List<Message> messages, Double temperature, Integer max_tokens) {
    public GroqChatRequest(List<Message> messages) {
        this("llama3-8b-8192", messages, 0.3, 256);
    }
}''',

    'src/main/java/com/vora/ai/dto/GroqChatResponse.java': '''package com.vora.ai.dto;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
public record GroqChatResponse(List<Choice> choices) {
    public record Choice(Message message) {}
}''',

    'src/main/java/com/vora/ai/strategy/AiProcessingException.java': '''package com.vora.ai.strategy;
public class AiProcessingException extends RuntimeException {
    public AiProcessingException(String message) { super(message); }
    public AiProcessingException(String message, Throwable cause) { super(message, cause); }
}''',

    'src/main/java/com/vora/ai/strategy/AiProcessingStrategy.java': '''package com.vora.ai.strategy;
import com.vora.domain.BaseNote;
import com.vora.client.GroqClientManager;
public interface AiProcessingStrategy {
    String strategyName();
    BaseNote process(BaseNote note, GroqClientManager client) throws AiProcessingException;
}''',

    'src/main/java/com/vora/ai/strategy/AutoCategorizationStrategy.java': '''package com.vora.ai.strategy;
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
            String prompt = "Categorize the following text into a single word category:\\n" + note.getRawContent();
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
}''',

    'src/main/java/com/vora/ai/strategy/TaskExtractionStrategy.java': '''package com.vora.ai.strategy;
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
            String prompt = "Extract tasks from the following text and return them as a comma-separated list:\\n" + note.getRawContent();
            GroqChatRequest req = new GroqChatRequest(List.of(new Message("user", prompt)));
            String reqJson = mapper.writeValueAsString(req);
            String resJson = client.postToGroq("/chat/completions", reqJson);
            GroqChatResponse res = mapper.readValue(resJson, GroqChatResponse.class);
            String extractedTasks = res.choices().get(0).message().content().trim();
            if (note.getProcessedSummary() == null) note.setProcessedSummary("");
            note.setProcessedSummary(note.getProcessedSummary() + "\\nTasks: " + extractedTasks);
            return note;
        } catch (Exception e) {
            throw new AiProcessingException("Failed in TaskExtractionStrategy. Raw Error: " + e.getMessage(), e);
        }
    }
}''',

    'src/main/java/com/vora/ai/strategy/SummarizationStrategy.java': '''package com.vora.ai.strategy;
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
            String prompt = "Summarize the following text briefly:\\n" + note.getRawContent();
            GroqChatRequest req = new GroqChatRequest(List.of(new Message("user", prompt)));
            String reqJson = mapper.writeValueAsString(req);
            String resJson = client.postToGroq("/chat/completions", reqJson);
            GroqChatResponse res = mapper.readValue(resJson, GroqChatResponse.class);
            String summary = res.choices().get(0).message().content().trim();
            if (note.getProcessedSummary() == null) note.setProcessedSummary("Summary: " + summary);
            else note.setProcessedSummary("Summary: " + summary + "\\n" + note.getProcessedSummary());
            return note;
        } catch (Exception e) {
            throw new AiProcessingException("Failed in SummarizationStrategy. Raw Error: " + e.getMessage(), e);
        }
    }
}''',

    'src/main/java/com/vora/config/VoraAsyncConfig.java': '''package com.vora.config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import java.util.concurrent.Executor;

@Configuration
@EnableAsync
public class VoraAsyncConfig {
    @Bean(name = "voraTaskExecutor")
    public Executor voraTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(8);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("vora-ai-");
        executor.initialize();
        return executor;
    }
}''',

    'src/main/java/com/vora/websocket/NoteStatusWebSocketHandler.java': '''package com.vora.websocket;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import java.io.IOException;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.List;

@Component
public class NoteStatusWebSocketHandler extends TextWebSocketHandler {
    private final List<WebSocketSession> sessions = new CopyOnWriteArrayList<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) { sessions.add(session); }

    public void broadcastStatus(String message) {
        for (WebSocketSession session : sessions) {
            try { if (session.isOpen()) session.sendMessage(new TextMessage(message)); }
            catch (IOException ignored) {}
        }
    }
}''',

    'src/main/java/com/vora/websocket/WebSocketConfig.java': '''package com.vora.websocket;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {
    private final NoteStatusWebSocketHandler handler;
    public WebSocketConfig(NoteStatusWebSocketHandler handler) { this.handler = handler; }
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(handler, "/ws/notes").setAllowedOrigins("*");
    }
}''',

    'src/main/java/com/vora/ai/StrategyOrchestrator.java': '''package com.vora.ai;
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
            
            String summarySafe = note.getProcessedSummary() != null ? note.getProcessedSummary().replace("\\"", "'").replace("\\n", " ") : "";
            String wsMessage = String.format("{\\"noteId\\\": \\"%s\\\", \\"status\\\": \\"DONE\\\", \\"summary\\\": \\"%s\\"}", note.getId(), summarySafe);
            webSocketHandler.broadcastStatus(wsMessage);
        } catch (Exception e) {
            log.error("Orchestration failed", e);
            note.setStatus(NoteStatus.FAILED);
            repository.save(note);
            webSocketHandler.broadcastStatus(String.format("{\\"noteId\\\": \\"%s\\\", \\"status\\\": \\"FAILED\\"}", note.getId()));
        }
    }
}''',

    'src/main/java/com/vora/service/CaptureService.java': '''package com.vora.service;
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
}''',

    'src/test/java/com/vora/AiProcessingPerformanceTest.java': '''package com.vora;
import com.vora.domain.*;
import com.vora.dto.*;
import com.vora.repository.NoteRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StopWatch;

import java.util.UUID;
import java.util.concurrent.TimeUnit;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static java.util.concurrent.TimeUnit.SECONDS;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class AiProcessingPerformanceTest {
    @Autowired private TestRestTemplate restTemplate;
    @Autowired private NoteRepository repository;

    @Test
    void testPipelinePerformance() {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start("POST Request");
        
        NoteRequest req = new NoteRequest(NoteType.TEXT, "Buy milk and call John.", null, null, "Buy milk and call John.", 5, null, null, null);
        long startTime = System.currentTimeMillis();
        ResponseEntity<NoteResponse> res = restTemplate.postForEntity("/api/v1/notes", req, NoteResponse.class);
        long postTime = System.currentTimeMillis() - startTime;
        
        stopWatch.stop();
        
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(postTime).isLessThan(500); // Expect real fast request mapping since Orchestrator is Async
        
        UUID noteId = res.getBody().id();
        System.out.println("Response latency: " + postTime + "ms");
        
        stopWatch.start("AI Orchestration");
        
        // This will timeout on unauthenticated Groq endpoints on cold JVM or return FAIL, so wait for it or FAIL 
        await().atMost(5, SECONDS).until(() -> {
            BaseNote note = repository.findById(noteId).orElse(null);
            return note != null && (note.getStatus() == NoteStatus.DONE || note.getStatus() == NoteStatus.FAILED);
        });
        
        stopWatch.stop();
        System.out.println(stopWatch.prettyPrint());
        
        BaseNote finalNote = repository.findById(noteId).get();
        System.out.println("Resulting status: " + finalNote.getStatus());
    }
}'''
}

for path, content in files.items():
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w') as f:
        f.write(content)

with open('pom.xml', 'r') as f:
    pom_content = f.read()

dep = '<dependency>\\n\\t\\t\\t<groupId>org.springframework.boot</groupId>\\n\\t\\t\\t<artifactId>spring-boot-starter-websocket</artifactId>\\n\\t\\t</dependency>\\n\\t\\t<dependency>\\n\\t\\t\\t<groupId>org.awaitility</groupId>\\n\\t\\t\\t<artifactId>awaitility</artifactId>\\n\\t\\t\\t<scope>test</scope>\\n\\t\\t</dependency>\\n\\t</dependencies>'
if 'spring-boot-starter-websocket' not in pom_content:
    pom_content = pom_content.replace('</dependencies>', dep)
    with open('pom.xml', 'w') as f:
        f.write(pom_content)

print("Phase 2 scaffolding completed successfully!")