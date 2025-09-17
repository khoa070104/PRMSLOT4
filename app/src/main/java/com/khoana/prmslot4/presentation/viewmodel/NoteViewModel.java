package com.khoana.prmslot4.presentation.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.khoana.prmslot4.domain.entity.Note;
import com.khoana.prmslot4.domain.repository.NoteRepository;
import com.khoana.prmslot4.domain.usecase.AddNoteUseCase;
import com.khoana.prmslot4.domain.usecase.DeleteNoteUseCase;
import com.khoana.prmslot4.domain.usecase.GetNotesUseCase;
import com.khoana.prmslot4.domain.usecase.UndoDeleteNoteUseCase;

import java.util.List;
import java.util.UUID;

public class NoteViewModel extends ViewModel {
    private final AddNoteUseCase addNoteUseCase;
    private final DeleteNoteUseCase deleteNoteUseCase;
    private final UndoDeleteNoteUseCase undoDeleteNoteUseCase;
    private final GetNotesUseCase getNotesUseCase;

    private final MutableLiveData<List<Note>> notesLiveData = new MutableLiveData<>();

    public NoteViewModel(NoteRepository repository) {
        this.addNoteUseCase = new AddNoteUseCase(repository);
        this.deleteNoteUseCase = new DeleteNoteUseCase(repository);
        this.undoDeleteNoteUseCase = new UndoDeleteNoteUseCase(repository);
        this.getNotesUseCase = new GetNotesUseCase(repository);
        refresh();
    }

    public LiveData<List<Note>> getNotes() { return notesLiveData; }

    public void addNote(String content) {
        if (content == null) return;
        String trimmed = content.trim();
        if (trimmed.isEmpty()) return;
        addNoteUseCase.execute(new Note(UUID.randomUUID().toString(), trimmed));
        refresh();
    }

    public void deleteNote(String id) {
        deleteNoteUseCase.execute(id);
        refresh();
    }

    public void undoDelete() {
        undoDeleteNoteUseCase.execute();
        refresh();
    }

    public void refresh() { notesLiveData.setValue(getNotesUseCase.execute()); }
}


