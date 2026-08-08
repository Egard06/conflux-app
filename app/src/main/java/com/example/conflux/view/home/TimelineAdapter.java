package com.example.conflux.view.home;

import android.app.AlertDialog;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.conflux.R;
import com.example.conflux.model.TaskEntity;
import java.util.ArrayList;
import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TimelineAdapter extends RecyclerView.Adapter<TimelineAdapter.ViewHolder> {
    private List<TaskEntity> tasks = new ArrayList<>();
    private OnTaskActionListener listener;

    public interface OnTaskActionListener {
        void onEditTask(TaskEntity task);
        void onDeleteTask(TaskEntity task);
    }

    public TimelineAdapter(OnTaskActionListener listener) {
        this.listener = listener;
    }

    public void setTasks(List<TaskEntity> tasks) {
        this.tasks = tasks;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_agenda_timeline, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TaskEntity task = tasks.get(position);
        Log.d("TIMELINE", "Binding task: " + task.getTitle() + " | time=" + task.getTime() + " | date=" + task.getDate());
        holder.title.setText(task.getTitle());

        // ✅ Tampilkan WAKTU jika ada, jika tidak tampilkan TANGGAL
        if (task.getTime() != null && !task.getTime().isEmpty()) {
            holder.time.setText(task.getTime());
            holder.time.setVisibility(View.VISIBLE);
            Log.d("TIMELINE", "Set time: " + task.getTime());
        } else if (task.getDate() != null) {
            // Format tanggal: "03 Des 2025"
            try {
                SimpleDateFormat input = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                SimpleDateFormat output = new SimpleDateFormat("dd MMM yyyy", new Locale("id"));
                Date date = input.parse(task.getDate());
                holder.time.setText(output.format(date));
                holder.time.setVisibility(View.VISIBLE);
                Log.d("TIMELINE", "Set date: " + date);
            } catch (Exception e) {
                holder.time.setText(task.getDate());
                holder.time.setVisibility(View.VISIBLE);
            }
        } else {
            holder.time.setVisibility(View.GONE);
        }

        // ✅ Pastikan judul selalu muncul
        holder.title.setVisibility(View.VISIBLE);

        // Long click untuk edit/hapus
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                new AlertDialog.Builder(v.getContext())
                        .setTitle("Opsi Tugas")
                        .setItems(new String[]{"Edit", "Hapus"}, (dialog, which) -> {
                            if (which == 0) {
                                listener.onEditTask(task);
                            } else {
                                listener.onDeleteTask(task);
                            }
                        })
                        .show();
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView time, title;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            time = itemView.findViewById(R.id.textViewTime);
            title = itemView.findViewById(R.id.textViewTitle);
        }
    }
}