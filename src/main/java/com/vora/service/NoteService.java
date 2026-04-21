package com.vora.service;
import com.vora.domain.BaseNote;
import com.vora.dto.*;
import com.vora.factory.NoteFactory;
import com.vora.repository.NoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NoteService {
    private final NoteRepository repo;
    private final NoteFactory factory;

    public NoteResponse createNote(NoteRequest req) {
        BaseNote note = factory.create(req.type(), req);
        note = repo.save(note);
        return new NoteResponse(note.getId(), req.type(), note.getStatus(), note.getCreatedAt());
    }

    public List<BaseNote> getAllNotes() {
        return repo.findAll(PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "createdAt"))).getContent();
    }

    public BaseNote getNoteById(UUID id) { return repo.findById(id).orElseThrow(() -> new RuntimeException("Not found")); }
}