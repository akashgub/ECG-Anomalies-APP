package com.example.ecganomalies.ui.main.education;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.ecganomalies.R;
import com.example.ecganomalies.model.ECGContent;
import java.util.List;

public class ECGContentAdapter extends RecyclerView.Adapter<ECGContentAdapter.ViewHolder> {

    private List<ECGContent> contentList;

    public ECGContentAdapter(List<ECGContent> contentList) {
        this.contentList = contentList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_ecg_content, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ECGContent content = contentList.get(position);
        holder.tvTitle.setText(content.getTitle());
        holder.tvDescription.setText(content.getDescription());

        // Toggle expanded state
        holder.itemView.setOnClickListener(v -> {
            boolean expanded = content.isExpanded();
            content.setExpanded(!expanded);
            notifyItemChanged(position);
        });

        if (content.isExpanded()) {
            holder.expandedContent.setVisibility(View.VISIBLE);
            holder.tvNormal.setText(content.getNormalCharacteristics());
            holder.tvAbnormal.setText(content.getAbnormalCharacteristics());
        } else {
            holder.expandedContent.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return contentList == null ? 0 : contentList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDescription, tvNormal, tvAbnormal;
        View expandedContent;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvNormal = itemView.findViewById(R.id.tvNormal);
            tvAbnormal = itemView.findViewById(R.id.tvAbnormal);
            expandedContent = itemView.findViewById(R.id.expandedContent);
        }
    }
}