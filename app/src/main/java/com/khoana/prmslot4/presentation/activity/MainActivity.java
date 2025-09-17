package com.khoana.prmslot4.presentation.activity;

import android.content.ClipData;
import android.os.Bundle;
import android.view.DragEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;
import com.khoana.prmslot4.R;
import com.khoana.prmslot4.data.repository.NoteRepositoryImpl;
import com.khoana.prmslot4.domain.entity.Note;
import com.khoana.prmslot4.presentation.adapter.NoteAdapter;
import com.khoana.prmslot4.presentation.util.SimpleTextWatcher;
import com.khoana.prmslot4.presentation.viewmodel.NoteViewModel;

public class MainActivity extends AppCompatActivity {

    private EditText editTextNote;
    private Button btnAdd;
    private RecyclerView recyclerNotes;
    private FrameLayout trashArea;
    private View trashHighlight;
    private ImageView trashBin;

    private NoteViewModel viewModel;
    private NoteAdapter adapter;
    private Note draggingNote;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextNote = findViewById(R.id.editTextNote);
        btnAdd = findViewById(R.id.btnAdd);
        recyclerNotes = findViewById(R.id.recyclerNotes);
        trashArea = findViewById(R.id.trashArea);
        trashHighlight = findViewById(R.id.trashHighlight);
        trashBin = findViewById(R.id.trashBin);

        viewModel = new ViewModelProvider(this, new ViewModelProvider.Factory() {
            @NonNull
            @Override
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                return (T) new NoteViewModel(new NoteRepositoryImpl());
            }
        }).get(NoteViewModel.class);

        recyclerNotes.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NoteAdapter((view, note) -> {
            draggingNote = note;
            ClipData data = ClipData.newPlainText("note", note.getContent());
            view.startDragAndDrop(data, new View.DragShadowBuilder(view), view, 0);
        });
        recyclerNotes.setAdapter(adapter);

        viewModel.getNotes().observe(this, notes -> adapter.submitList(notes));

        editTextNote.addTextChangedListener(new SimpleTextWatcher(text -> btnAdd.setEnabled(text.trim().length() > 0)));
        btnAdd.setOnClickListener(v -> {
            String content = editTextNote.getText().toString().trim();
            if (content.isEmpty()) return;
            if (content.length() > 500) {
                Snackbar.make(v, "Note too long (max 500)", Snackbar.LENGTH_SHORT).show();
                return;
            }
            viewModel.addNote(content);
            editTextNote.getText().clear();
        });

        trashArea.setOnDragListener((view, event) -> {
            switch (event.getAction()) {
                case DragEvent.ACTION_DRAG_STARTED:
                    return true;
                case DragEvent.ACTION_DRAG_ENTERED:
                    trashHighlight.setVisibility(View.VISIBLE);
                    return true;
                case DragEvent.ACTION_DRAG_EXITED:
                    trashHighlight.setVisibility(View.GONE);
                    return true;
                case DragEvent.ACTION_DROP:
                    if (draggingNote != null) {
                        viewModel.deleteNote(draggingNote.getId());
                        Snackbar.make(recyclerNotes, R.string.msg_note_deleted, Snackbar.LENGTH_LONG)
                                .setAction(R.string.action_undo, vv -> viewModel.undoDelete())
                                .show();
                        draggingNote = null;
                    }
                    trashHighlight.setVisibility(View.GONE);
                    return true;
                case DragEvent.ACTION_DRAG_ENDED:
                    trashHighlight.setVisibility(View.GONE);
                    return true;
                default:
                    return false;
            }
        });
    }
}


