package com.vora.dto;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.vora.domain.NoteType;
import com.vora.domain.Priority;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record NoteRequest(NoteType type, String rawContent, String audioUrl, Integer durationSeconds, String content, Integer wordCount, String title, LocalDateTime dueDate, Priority priority) {}