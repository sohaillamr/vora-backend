package com.vora.domain;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;
@Entity
@Getter @Setter
public class TextNote extends BaseNote {
    private String content;
    private Integer wordCount;
}