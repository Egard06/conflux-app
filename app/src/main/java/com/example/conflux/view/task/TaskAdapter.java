package com.example.conflux.view.task;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.conflux.R;
import com.example.conflux.model.TaskEntity;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.ViewHolder> {
    private List<TaskEntity> tasks = new ArrayList<>();
    private boolean isAcademic;
    private OnTaskActionListener listener;

    public interface OnTaskActionListener {
        void onEditTask(TaskEntity task);
        void onDeleteTask(TaskEntity task);
    }

    public TaskAdapter(boolean isAcademic, OnTaskActionListener listener) {
        this.isAcademic = isAcademic;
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
                .inflate(R.layout.item_agenda, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TaskEntity task = tasks.get(position);
        holder.title.setText(task.getTitle());

        // Sembunyikan semua elemen teks
        holder.imageViewWarning.setVisibility(View.GONE);
        holder.time.setVisibility(View.GONE);
        holder.deadline.setVisibility(View.GONE);
        holder.date.setVisibility(View.GONE);

        if ("Deadline".equals(task.getCategory())) {
            holder.imageViewWarning.setVisibility(View.VISIBLE);
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                Date date = inputFormat.parse(task.getDate());
                SimpleDateFormat outputFormat = new SimpleDateFormat("EEEE, dd MMMM yyyy", new Locale("id"));
                String formatted = "Deadline: " + outputFormat.format(date);
                holder.deadline.setText(formatted);
                holder.deadline.setVisibility(View.VISIBLE);
            } catch (Exception e) {
                holder.deadline.setText("Deadline: " + task.getDate());
                holder.deadline.setVisibility(View.VISIBLE);
            }
        } else if (task.isPriority() && isToday(task.getDate())) {
            holder.time.setText(task.getTime());
            holder.time.setVisibility(View.VISIBLE);
        } else {
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                Date date = inputFormat.parse(task.getDate());
                SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMMM yyyy", new Locale("id"));
                holder.date.setText(outputFormat.format(date));
                holder.date.setVisibility(View.VISIBLE);
            } catch (Exception e) {
                holder.date.setText(task.getDate());
                holder.date.setVisibility(View.VISIBLE);
            }
        }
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

    private boolean isToday(String dateStr) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        try {
            Date taskDate = sdf.parse(dateStr);
            Date today = new Date();
            return sdf.format(taskDate).equals(sdf.format(today));
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, time, deadline, date;
        ImageView imageViewWarning;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.textViewTitle);
            time = itemView.findViewById(R.id.textViewTime);
            deadline = itemView.findViewById(R.id.textViewDeadline);
            date = itemView.findViewById(R.id.textViewDate);
            imageViewWarning = itemView.findViewById(R.id.imageViewWarning);
        }
    }
}