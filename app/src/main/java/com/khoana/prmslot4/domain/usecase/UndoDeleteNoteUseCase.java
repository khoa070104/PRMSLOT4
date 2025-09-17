package com.khoana.prmslot4.domain.usecase;

import com.khoana.prmslot4.domain.repository.NoteRepository;

public class UndoDeleteNoteUseCase {
    private final NoteRepository repository;
    public UndoDeleteNoteUseCase(NoteRepository repository) { this.repository = repository; }
    public void execute() { repository.undoDelete(); }
}


