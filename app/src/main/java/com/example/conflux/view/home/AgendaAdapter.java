package com.example.conflux.view.home;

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

public class AgendaAdapter extends RecyclerView.Adapter<AgendaAdapter.ViewHolder> {
    private List<TaskEntity> tasks = new ArrayList<>();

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
        holder.time.setText(task.getTime());

        if ("Deadline".equals(task.getCategory())) {
            holder.imageViewWarning.setVisibility(View.VISIBLE);
            try {
                SimpleDateFormat input = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                SimpleDateFormat output = new SimpleDateFormat("EEEE, dd MMMM yyyy", new Locale("id"));
                Date date = input.parse(task.getDate());
                holder.deadline.setText("(Deadline: " + output.format(date) + ")");
                holder.deadline.setVisibility(View.VISIBLE);
            } catch (Exception e) {
                holder.deadline.setVisibility(View.GONE);
            }
        } else {
            holder.imageViewWarning.setVisibility(View.GONE);
        }

        if (!"Deadline".equals(task.getCategory()) && task.getDate() != null) {
            try {
                SimpleDateFormat input = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                SimpleDateFormat output = new SimpleDateFormat("dd MMMM yyyy", new Locale("id"));
                Date date = input.parse(task.getDate());
                holder.date.setText(output.format(date));
                holder.date.setVisibility(View.VISIBLE);
            } catch (Exception e) {
                holder.date.setVisibility(View.GONE);
            }
        } else {
            holder.date.setVisibility(View.GONE);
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