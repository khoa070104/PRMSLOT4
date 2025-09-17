package com.khoana.prmslot4;

import android.annotation.SuppressLint;
import android.content.ClipData;
import android.os.Bundle;
import android.view.DragEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;

import com.google.android.material.snackbar.Snackbar;

public class MainActivity extends AppCompatActivity {

    private EditText editTextNote;
    private Button btnAdd;
    private LinearLayout notesLayout;
    private FrameLayout trashArea;
    private View trashHighlight;
    private ImageView trashBin;
    private View selectedView;
    private int normalNoteBgRes() { return R.drawable.bg_note; }
    private int selectedNoteBgRes() { return R.drawable.bg_note_selected; }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextNote = findViewById(R.id.editTextNote);
        btnAdd = findViewById(R.id.btnAdd);
        notesLayout = findViewById(R.id.notesLayout);
        trashArea = findViewById(R.id.trashArea);
        trashHighlight = findViewById(R.id.trashHighlight);
        trashBin = findViewById(R.id.trashBin);

        // TextWatcher: enable/disable add button
        editTextNote.addTextChangedListener(new SimpleTextWatcher(text -> {
            btnAdd.setEnabled(text.trim().length() > 0);
        }));

        btnAdd.setOnClickListener(v -> {
            String noteText = editTextNote.getText().toString().trim();
            if (noteText.isEmpty()) {
                return;
            }
            if (noteText.length() > 500) {
                Toast.makeText(this, "Note too long (max 500)", Toast.LENGTH_SHORT).show();
                return;
            }
            TextView noteView = createNoteTextView(noteText);
            notesLayout.addView(noteView);
            editTextNote.getText().clear();
        });

        // Drag target: trashArea (đã hợp nhất icon + drop area)
        trashArea.setOnDragListener(this::onTrashDrag);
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
        CharSequence text = (v instanceof TextView) ? ((TextView) v).getText() : "note";
        ClipData data = ClipData.newPlainText("note", text);
        View.DragShadowBuilder shadowBuilder = new View.DragShadowBuilder(v);
        v.startDragAndDrop(data, shadowBuilder, v, 0);
        trashHighlight.setVisibility(View.VISIBLE);
        ViewCompat.setElevation(trashArea, dp(8));
    }

    private boolean onTrashDrag(View view, DragEvent event) {
        View draggedView = (View) event.getLocalState();
        switch (event.getAction()) {
            case DragEvent.ACTION_DRAG_STARTED:
                return true;
            case DragEvent.ACTION_DRAG_ENTERED:
                // highlight khi vào vùng thùng rác
                trashHighlight.setVisibility(View.VISIBLE);
                trashHighlight.setBackgroundResource(R.drawable.bg_trash_highlight);
                trashHighlight.setAlpha(1f);
                return true;
            case DragEvent.ACTION_DRAG_LOCATION:
                return true;
            case DragEvent.ACTION_DRAG_EXITED:
                // reset highlight khi thoát vùng
                trashHighlight.setAlpha(0.6f);
                trashHighlight.setVisibility(View.GONE);
                return true;
            case DragEvent.ACTION_DROP:
                if (draggedView != null && draggedView.getParent() instanceof ViewGroup) {
                    // xóa và cho phép Undo
                    ViewGroup parent = (ViewGroup) draggedView.getParent();
                    int index = parent.indexOfChild(draggedView);
                    CharSequence delText = (draggedView instanceof TextView) ? ((TextView) draggedView).getText() : "";
                    parent.removeView(draggedView);
                    showUndoSnackbar(delText, index, parent, draggedView);
                    if (selectedView == draggedView) {
                        selectedView = null;
                    }
                }
                return true;
            case DragEvent.ACTION_DRAG_ENDED:
                // kết thúc drag: ẩn highlight
                trashHighlight.setVisibility(View.GONE);
                ViewCompat.setElevation(trashArea, 0f);
                return true;
            default:
                return false;
        }
    }

    private void showUndoSnackbar(CharSequence deletedText, int index, ViewGroup parent, View draggedView) {
        Snackbar.make(parent, R.string.msg_note_deleted, Snackbar.LENGTH_LONG)
                .setAction(R.string.action_undo, v -> {
                    if (draggedView.getParent() == null) {
                        // khôi phục đúng vị trí cũ
                        parent.addView(draggedView, Math.max(0, Math.min(index, parent.getChildCount())));
                        draggedView.setBackgroundResource(normalNoteBgRes());
                        draggedView.setAlpha(1f);
                    }
                })
                .show();
    }

    // No need to branch for dark mode; bg_note resolves via theme attrs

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


