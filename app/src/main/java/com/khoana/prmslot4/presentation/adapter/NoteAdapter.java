package com.khoana.prmslot4.presentation.adapter;

import android.content.ClipData;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.khoana.prmslot4.R;
import com.khoana.prmslot4.domain.entity.Note;

public class NoteAdapter extends ListAdapter<Note, NoteAdapter.NoteVH> {

    public interface OnStartDragListener { void onStartDrag(View view, Note note); }

    private final OnStartDragListener startDragListener;

    public NoteAdapter(OnStartDragListener startDragListener) {
        super(DIFF);
        this.startDragListener = startDragListener;
    }

    private static final DiffUtil.ItemCallback<Note> DIFF = new DiffUtil.ItemCallback<Note>() {
        @Override
        public boolean areItemsTheSame(@NonNull Note oldItem, @NonNull Note newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Note oldItem, @NonNull Note newItem) {
            return oldItem.getContent().equals(newItem.getContent());
        }
    };

    @NonNull
    @Override
    public NoteVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_note, parent, false);
        return new NoteVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteVH holder, int position) {
        Note note = getItem(position);
        holder.tvNote.setText(note.getContent());
        holder.itemView.setOnLongClickListener(v -> {
            if (startDragListener != null) startDragListener.onStartDrag(v, note);
            return true;
        });
    }

    static class NoteVH extends RecyclerView.ViewHolder {
        final TextView tvNote;
        NoteVH(@NonNull View itemView) {
            super(itemView);
            tvNote = itemView.findViewById(R.id.tvNote);
        }
    }
}


