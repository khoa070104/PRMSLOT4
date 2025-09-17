package com.khoana.prmslot4.domain.repository;

import com.khoana.prmslot4.domain.entity.Note;

import java.util.List;

public interface NoteRepository {
    List<Note> getNotes();
    void addNote(Note note);
    void deleteNote(String noteId);
    void undoDelete();
}


