package com.khoana.prmslot4.domain.usecase;

import com.khoana.prmslot4.domain.entity.Note;
import com.khoana.prmslot4.domain.repository.NoteRepository;

import java.util.List;

public class GetNotesUseCase {
    private final NoteRepository repository;
    public GetNotesUseCase(NoteRepository repository) { this.repository = repository; }
    public List<Note> execute() { return repository.getNotes(); }
}


