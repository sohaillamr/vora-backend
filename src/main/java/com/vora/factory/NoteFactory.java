package com.vora.factory;
import com.vora.builder.NoteBuilder;
import com.vora.domain.*;
import com.vora.dto.NoteRequest;
import org.springframework.stereotype.Component;

@Component
public class NoteFactory {
    public BaseNote create(NoteType type, NoteRequest req) {
        BaseNote note = switch(type) {
            case VOICE -> new NoteBuilder.Voice().audioUrl(req.audioUrl()).durationSeconds(req.durationSeconds()).build();
            case TEXT -> new NoteBuilder.Text().content(req.content()).wordCount(req.wordCount()).build();
            case TASK -> new NoteBuilder.Task().title(req.title()).dueDate(req.dueDate()).priority(req.priority()).build();
        };
        note.setRawContent(req.rawContent());
        return note;
    }
}