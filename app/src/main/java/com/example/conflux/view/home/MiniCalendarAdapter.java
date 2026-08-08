package com.example.conflux.view.home;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.conflux.R;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MiniCalendarAdapter extends RecyclerView.Adapter<MiniCalendarAdapter.ViewHolder> {
    private List<String> dates = new ArrayList<>();
    private List<Boolean> hasDeadline = new ArrayList<>();

    public void setDates(List<String> dates) {
        this.dates = dates;
        notifyDataSetChanged();
    }

    public void setHasDeadline(List<Boolean> hasDeadline) {
        this.hasDeadline = hasDeadline;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_calendar_day, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String date = dates.get(position);
        boolean deadline = hasDeadline.get(position);

        holder.textViewDate.setText(date);
        holder.imageViewWarning.setVisibility(deadline ? View.VISIBLE : View.GONE);
    }

    @Override
    public int getItemCount() {
        return dates.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textViewDate;
        ImageView imageViewWarning;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewDate = itemView.findViewById(R.id.textViewDate);
            imageViewWarning = itemView.findViewById(R.id.imageViewWarning);
        }
    }
}