package com.vora.domain;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;
@Entity
@Getter @Setter
public class VoiceNote extends BaseNote {
    private String audioUrl;
    private Integer durationSeconds;
}