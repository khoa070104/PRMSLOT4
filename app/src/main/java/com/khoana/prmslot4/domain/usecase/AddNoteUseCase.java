package com.khoana.prmslot4.domain.usecase;

import com.khoana.prmslot4.domain.entity.Note;
import com.khoana.prmslot4.domain.repository.NoteRepository;

public class AddNoteUseCase {
    private final NoteRepository repository;
    public AddNoteUseCase(NoteRepository repository) { this.repository = repository; }
    public void execute(Note note) { repository.addNote(note); }
}


