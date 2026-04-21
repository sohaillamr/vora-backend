package com.vora.domain;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
@Entity
@Getter @Setter
public class TaskNote extends BaseNote {
    private String title;
    private LocalDateTime dueDate;
    @Enumerated(EnumType.STRING)
    private Priority priority;
}