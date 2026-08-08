package com.example.conflux.view.material;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.conflux.R;
import com.example.conflux.model.MaterialEntity;
import java.util.ArrayList;
import java.util.List;

public class MaterialAdapter extends RecyclerView.Adapter<MaterialAdapter.ViewHolder> {
    private List<MaterialEntity> materials = new ArrayList<>();

    public void setMaterials(List<MaterialEntity> materials) {
        this.materials = materials;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_material, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MaterialEntity material = materials.get(position);
        holder.title.setText(material.getTitle());
        holder.category.setText(material.getCategory());
        holder.desc.setText(material.getDescription());
    }

    @Override
    public int getItemCount() {
        return materials.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, category, desc;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.textViewMaterialTitle);
            category = itemView.findViewById(R.id.textViewMaterialCategory);
            desc = itemView.findViewById(R.id.textViewMaterialDesc);
        }
    }
}