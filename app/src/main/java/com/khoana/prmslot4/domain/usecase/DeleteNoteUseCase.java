package com.khoana.prmslot4.domain.usecase;

import com.khoana.prmslot4.domain.repository.NoteRepository;

public class DeleteNoteUseCase {
    private final NoteRepository repository;
    public DeleteNoteUseCase(NoteRepository repository) { this.repository = repository; }
    public void execute(String noteId) { repository.deleteNote(noteId); }
}


