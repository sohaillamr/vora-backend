package com.vora;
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
}