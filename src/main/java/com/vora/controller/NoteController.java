package com.vora.controller;
import com.vora.domain.BaseNote;
import com.vora.dto.*;
import com.vora.service.CaptureService;
import com.vora.service.NoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notes")
@RequiredArgsConstructor
public class NoteController {
    private final NoteService service;
    private final CaptureService captureService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NoteResponse createNote(@RequestBody NoteRequest req) { return captureService.captureAndProcess(req); }

    @GetMapping
    public List<BaseNote> getAllNotes() { return service.getAllNotes(); }

    @GetMapping("/{id}")
    public BaseNote getNoteById(@PathVariable UUID id) { return service.getNoteById(id); }
}