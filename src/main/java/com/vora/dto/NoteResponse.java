package com.vora.dto;
import com.vora.domain.NoteStatus;
import com.vora.domain.NoteType;
import java.time.LocalDateTime;
import java.util.UUID;
public record NoteResponse(UUID id, NoteType type, NoteStatus status, LocalDateTime createdAt) {}