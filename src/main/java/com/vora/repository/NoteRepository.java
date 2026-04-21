package com.vora.repository;
import com.vora.domain.BaseNote;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface NoteRepository extends JpaRepository<BaseNote, UUID> {}