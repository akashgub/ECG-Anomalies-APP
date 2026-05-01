package com.example.ecganomalies.ui.main.ecg;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.ecganomalies.R;
import com.example.ecganomalies.data.local.entity.ECGAnalysisEntity;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AnalysisHistoryAdapter extends RecyclerView.Adapter<AnalysisHistoryAdapter.ViewHolder> {

    private List<ECGAnalysisEntity> items = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());

    public void setItems(List<ECGAnalysisEntity> items) {
        this.items = items != null ? items : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_analysis_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ECGAnalysisEntity entity = items.get(position);
        holder.tvResult.setText(entity.getResult() != null ? entity.getResult() : "Unknown");
        holder.tvConfidence.setText(String.format(Locale.getDefault(), "%.1f%%", entity.getConfidenceScore() * 100));
        holder.tvTimestamp.setText(entity.getTimestamp() != null ? dateFormat.format(entity.getTimestamp()) : "");

        // Anomaly badge
        if (entity.isAnomalyDetected()) {
            holder.tvAnomalyBadge.setText("⚠ Anomaly Detected");
            holder.tvAnomalyBadge.setBackgroundColor(0x33F44336); // red transparent
        } else {
            holder.tvAnomalyBadge.setText("✓ Normal");
            holder.tvAnomalyBadge.setBackgroundColor(0x334CAF50); // green transparent
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvResult, tvConfidence, tvTimestamp, tvAnomalyBadge;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvResult = itemView.findViewById(R.id.tvResult);
            tvConfidence = itemView.findViewById(R.id.tvConfidence);
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);
            tvAnomalyBadge = itemView.findViewById(R.id.tvAnomalyBadge);
        }
    }
}