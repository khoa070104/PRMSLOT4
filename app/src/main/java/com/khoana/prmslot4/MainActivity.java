package com.khoana.prmslot4;

import android.annotation.SuppressLint;
import android.content.ClipData;
import android.graphics.Color;
import android.os.Bundle;
import android.view.DragEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;

public class MainActivity extends AppCompatActivity {

    private EditText inputEditText;
    private Button addButton;
    private LinearLayout notesContainer;
    private ImageView trashImageView;
    private FrameLayout trashOverlay;
    private View selectedView;
    private int normalNoteBgRes() {
        return isDarkMode() ? R.drawable.note_bg_dark : R.drawable.note_bg_light;
    }

    private int selectedNoteBgRes() {
        return isDarkMode() ? R.drawable.note_bg_selected_dark : R.drawable.note_bg_selected_light;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputEditText = findViewById(R.id.etNote);
        addButton = findViewById(R.id.btnAdd);
        notesContainer = findViewById(R.id.notesContainer);
        trashImageView = findViewById(R.id.imgTrash);
        trashOverlay = findViewById(R.id.trashOverlay);

        // TextWatcher: enable/disable add button
        inputEditText.addTextChangedListener(new SimpleTextWatcher(text -> {
            addButton.setEnabled(text.trim().length() > 0);
        }));

        addButton.setOnClickListener(v -> {
            String noteText = inputEditText.getText().toString().trim();
            if (noteText.isEmpty()) {
                return;
            }
            TextView noteView = createNoteTextView(noteText);
            notesContainer.addView(noteView);
            inputEditText.getText().clear();
        });

        // Drag target: Trash bin and overlay
        trashImageView.setOnDragListener(this::onTrashDrag);
        trashOverlay.setOnDragListener(this::onTrashDrag);
    }

    private TextView createNoteTextView(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(16f);
        int margin = dp(8);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.setMargins(margin, margin, margin, margin);
        tv.setLayoutParams(lp);
        tv.setBackgroundResource(normalNoteBgRes());

        tv.setOnLongClickListener(v -> {
            toggleSelected(v);
            startDragForView(v);
            return true;
        });

        tv.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN && event.getEventTime() - event.getDownTime() > 200) {
                // optional: no-op placeholder
            }
            return false;
        });

        return tv;
    }

    private void toggleSelected(@NonNull View v) {
        if (selectedView != null) {
            selectedView.setAlpha(1f);
            selectedView.setBackgroundResource(normalNoteBgRes());
        }
        selectedView = v;
        v.setAlpha(0.95f);
        v.setBackgroundResource(selectedNoteBgRes());
    }

    @SuppressLint("ClickableViewAccessibility")
    private void startDragForView(@NonNull View v) {
        ClipData data = ClipData.newPlainText("note", "note");
        View.DragShadowBuilder shadowBuilder = new View.DragShadowBuilder(v);
        v.startDragAndDrop(data, shadowBuilder, v, 0);
        trashOverlay.setVisibility(View.VISIBLE);
    }

    private boolean onTrashDrag(View view, DragEvent event) {
        View draggedView = (View) event.getLocalState();
        switch (event.getAction()) {
            case DragEvent.ACTION_DRAG_STARTED:
                return true;
            case DragEvent.ACTION_DRAG_ENTERED:
                trashOverlay.setVisibility(View.VISIBLE);
                trashOverlay.setBackgroundResource(R.drawable.trash_highlight_red);
                trashOverlay.setAlpha(1f);
                return true;
            case DragEvent.ACTION_DRAG_LOCATION:
                return true;
            case DragEvent.ACTION_DRAG_EXITED:
                trashOverlay.setBackgroundResource(R.drawable.trash_highlight);
                trashOverlay.setAlpha(0.6f);
                return true;
            case DragEvent.ACTION_DROP:
                if (draggedView != null && draggedView.getParent() == notesContainer) {
                    int index = notesContainer.indexOfChild(draggedView);
                    CharSequence text = (draggedView instanceof TextView) ? ((TextView) draggedView).getText() : "";
                    notesContainer.removeView(draggedView);
                    showUndoSnackbar(text, index);
                    if (selectedView == draggedView) {
                        selectedView = null;
                    }
                }
                return true;
            case DragEvent.ACTION_DRAG_ENDED:
                trashOverlay.setVisibility(View.GONE);
                trashOverlay.setBackgroundResource(R.drawable.trash_highlight);
                if (draggedView != null && draggedView.getParent() == notesContainer) {
                    draggedView.setAlpha(1f);
                    draggedView.setBackgroundResource(normalNoteBgRes());
                    if (selectedView == draggedView) {
                        selectedView = null;
                    }
                }
                return true;
            default:
                return false;
        }
    }

    private void showUndoSnackbar(CharSequence deletedText, int index) {
        Snackbar.make(notesContainer, R.string.msg_note_deleted, Snackbar.LENGTH_LONG)
                .setAction(R.string.action_undo, v -> {
                    TextView restored = createNoteTextView(deletedText.toString());
                    notesContainer.addView(restored, Math.max(0, Math.min(index, notesContainer.getChildCount())));
                })
                .show();
    }

    private boolean isDarkMode() {
        int nightModeFlags = getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
        return nightModeFlags == android.content.res.Configuration.UI_MODE_NIGHT_YES;
    }

    private int dp(int value) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(value * density);
    }
}

// SimpleTextWatcher utility with lambda for afterTextChanged
class SimpleTextWatcher implements android.text.TextWatcher {
    public interface AfterChanged {
        void onAfterChanged(String text);
    }

    private final AfterChanged afterChanged;

    SimpleTextWatcher(AfterChanged afterChanged) {
        this.afterChanged = afterChanged;
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) { }

    @Override
    public void afterTextChanged(android.text.Editable s) {
        afterChanged.onAfterChanged(s.toString());
    }
}


