package com.example.conflux.view.material;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.conflux.R;
import com.example.conflux.model.FileEntity;
import java.util.ArrayList;
import java.util.List;

public class FileAdapter extends RecyclerView.Adapter<FileAdapter.ViewHolder> {
    private List<FileEntity> files = new ArrayList<>();

    public interface OnFileClickListener {
        void onFileClick(FileEntity file);
        void onEditClick(FileEntity file);
        void onDeleteClick(FileEntity file);
    }

    private OnFileClickListener listener;

    public void setOnFileClickListener(OnFileClickListener listener) {
        this.listener = listener;
    }

    public void setFiles(List<FileEntity> files) {
        this.files = files;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_file, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FileEntity file = files.get(position);
        holder.name.setText(file.getTitle());
        holder.content.setText(file.getFileType().equals("text") ? file.getContent() : "[File: " + file.getTitle() + "]");

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onFileClick(file);
            }
        });

        if (file.getFileType().equals("text")) {
            holder.edit.setVisibility(View.VISIBLE);
            holder.delete.setVisibility(View.VISIBLE);
        } else {
            holder.edit.setVisibility(View.GONE);
            holder.delete.setVisibility(View.VISIBLE);
        }

        holder.edit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(file);
            }
        });

        holder.delete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(file);
            }
        });
    }

    @Override
    public int getItemCount() {
        return files.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, content;
        ImageView edit, delete;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.textViewFileName);
            content = itemView.findViewById(R.id.textViewFileContent);
            edit = itemView.findViewById(R.id.imageViewEdit);
            delete = itemView.findViewById(R.id.imageViewDelete);
        }
    }
}