package com.khoana.prmslot4.data.repository;

import com.khoana.prmslot4.domain.entity.Note;
import com.khoana.prmslot4.domain.repository.NoteRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NoteRepositoryImpl implements NoteRepository {
    private final List<Note> notes = new ArrayList<>();
    private Note lastDeleted;
    private int lastDeletedIndex = -1;

    @Override
    public List<Note> getNotes() {
        return Collections.unmodifiableList(new ArrayList<>(notes));
    }

    @Override
    public void addNote(Note note) {
        notes.add(0, note);
    }

    @Override
    public void deleteNote(String noteId) {
        for (int i = 0; i < notes.size(); i++) {
            if (notes.get(i).getId().equals(noteId)) {
                lastDeleted = notes.remove(i);
                lastDeletedIndex = i;
                return;
            }
        }
        lastDeleted = null;
        lastDeletedIndex = -1;
    }

    @Override
    public void undoDelete() {
        if (lastDeleted != null && lastDeletedIndex >= 0 && lastDeletedIndex <= notes.size()) {
            notes.add(lastDeletedIndex, lastDeleted);
        }
        lastDeleted = null;
        lastDeletedIndex = -1;
    }
}


