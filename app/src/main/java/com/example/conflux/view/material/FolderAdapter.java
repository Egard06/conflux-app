package com.example.conflux.view.material;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.conflux.R;
import com.example.conflux.model.FolderEntity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.example.conflux.model.FolderWithCount;

public class FolderAdapter extends RecyclerView.Adapter<FolderAdapter.ViewHolder> {
    private List<FolderEntity> folders = new ArrayList<>();
    private Map<Integer, Integer> fileCounts = new HashMap<>(); // folderId -> count
    private OnFolderClickListener listener;

    // Ganti method setFoldersWithCounts menjadi:
    public void setFolderWithCounts(List<FolderWithCount> foldersWithCounts) {
        this.folders.clear();
        this.fileCounts.clear();

        for (FolderWithCount item : foldersWithCounts) {
            this.folders.add(item.getFolder());
            this.fileCounts.put(item.getFolder().getId(), item.getFileCount());
        }
        notifyDataSetChanged();
    }

    public void setOnFolderClickListener(OnFolderClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_folder, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FolderEntity folder = folders.get(position);
        holder.name.setText(folder.getName());

        // Ambil jumlah file berdasarkan folder ID
        int count = fileCounts.getOrDefault(folder.getId(), 0);
        holder.fileCount.setText(count + (count == 1 ? " File" : " Files"));

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onFolderClick(folder);
            }
        });

        holder.edit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(folder);
            }
        });

        holder.delete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(folder);
            }
        });
    }

    @Override
    public int getItemCount() {
        return folders.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, fileCount;
        ImageView edit, delete;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.textViewFolderName);
            fileCount = itemView.findViewById(R.id.textViewFileCount);
            edit = itemView.findViewById(R.id.imageViewEdit);
            delete = itemView.findViewById(R.id.imageViewDelete);
        }
    }

    public interface OnFolderClickListener {
        void onFolderClick(FolderEntity folder);
        void onEditClick(FolderEntity folder);
        void onDeleteClick(FolderEntity folder);
    }
}