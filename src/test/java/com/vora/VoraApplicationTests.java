package com.vora;
import com.vora.domain.NoteType;
import com.vora.domain.NoteStatus;
import com.vora.domain.BaseNote;
import com.vora.dto.NoteRequest;
import com.vora.repository.NoteRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class VoraApplicationTests {
    @Autowired private TestRestTemplate restTemplate;
    @Autowired private NoteRepository repository;

    @Test
    void testCreateTextNote() {
        NoteRequest req = new NoteRequest(NoteType.TEXT, "Raw", null, null, "Hello", 1, null, null, null);
        ResponseEntity<String> res = restTemplate.postForEntity("/api/v1/notes", req, String.class);
        
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        
        List<BaseNote> notes = repository.findAll();
        assertThat(notes).hasSize(1);
        assertThat(notes.get(0).getStatus()).isEqualTo(NoteStatus.PENDING);
    }
}