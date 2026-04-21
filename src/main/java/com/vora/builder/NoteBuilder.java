package com.vora.builder;
import com.vora.domain.*;
import java.util.Objects;
import java.time.LocalDateTime;
public class NoteBuilder {
    public static class Voice {
        private String audioUrl;
        private Integer durationSeconds;
        public Voice audioUrl(String audioUrl) { this.audioUrl = audioUrl; return this; }
        public Voice durationSeconds(Integer durationSeconds) { this.durationSeconds = durationSeconds; return this; }
        public VoiceNote build() {
            Objects.requireNonNull(audioUrl);
            VoiceNote n = new VoiceNote(); n.setAudioUrl(audioUrl); n.setDurationSeconds(durationSeconds); return n;
        }
    }
    public static class Text {
        private String content;
        private Integer wordCount;
        public Text content(String content) { this.content = content; return this; }
        public Text wordCount(Integer wordCount) { this.wordCount = wordCount; return this; }
        public TextNote build() {
            Objects.requireNonNull(content);
            TextNote n = new TextNote(); n.setContent(content); n.setWordCount(wordCount); return n;
        }
    }
    public static class Task {
        private String title;
        private LocalDateTime dueDate;
        private Priority priority;
        public Task title(String title) { this.title = title; return this; }
        public Task dueDate(LocalDateTime dueDate) { this.dueDate = dueDate; return this; }
        public Task priority(Priority priority) { this.priority = priority; return this; }
        public TaskNote build() {
            Objects.requireNonNull(title);
            TaskNote n = new TaskNote(); n.setTitle(title); n.setDueDate(dueDate); n.setPriority(priority); return n;
        }
    }
}