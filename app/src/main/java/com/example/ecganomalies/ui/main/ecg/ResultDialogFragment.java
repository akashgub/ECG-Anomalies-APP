package com.example.ecganomalies.ui.main.ecg;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import com.example.ecganomalies.R;
import com.example.ecganomalies.model.ECGAnalysisResult;

public class ResultDialogFragment extends DialogFragment {

    private static final String ARG_RESULT = "arg_result";
    private ECGAnalysisResult result;

    public static ResultDialogFragment newInstance(ECGAnalysisResult result) {
        ResultDialogFragment fragment = new ResultDialogFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_RESULT, result);  // ECGAnalysisResult must implement Serializable
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Make dialog background transparent for rounded corners
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            getDialog().getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        }
        return inflater.inflate(R.layout.dialog_ecg_result, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            result = (ECGAnalysisResult) getArguments().getSerializable(ARG_RESULT);
        }

        if (result == null) {
            dismiss();
            return;
        }

        ImageView ivIcon = view.findViewById(R.id.ivResultIcon);
        TextView tvCategory = view.findViewById(R.id.tvResultCategory);
        TextView tvConfidence = view.findViewById(R.id.tvConfidence);
        TextView tvDetails = view.findViewById(R.id.tvDetailedAnalysis);
        TextView tvRecommendations = view.findViewById(R.id.tvRecommendations);
        View btnFindDoctors = view.findViewById(R.id.btnFindDoctors);
        View btnClose = view.findViewById(R.id.btnClose);

        // Set icon and color based on result
        String prediction = result.getPrediction();
        if (prediction != null) {
            tvCategory.setText(prediction);
            switch (prediction.toLowerCase()) {
                case "normal":
                    ivIcon.setImageResource(R.drawable.ic_check_circle);
                    break;
                case "arrhythmia":
                    ivIcon.setImageResource(R.drawable.ic_warning);
                    break;
                case "ischemia":
                    ivIcon.setImageResource(R.drawable.ic_alert);
                    break;
                default:
                    ivIcon.setImageResource(R.drawable.ic_info);
            }
        }

        tvConfidence.setText(String.format("Confidence: %.1f%%", result.getConfidenceScore() * 100));
        tvDetails.setText(result.getDetailedAnalysis() != null ? result.getDetailedAnalysis() : "No details");
        tvRecommendations.setText(result.getRecommendations() != null ? result.getRecommendations() : "Please consult a cardiologist if symptoms persist.");

        // Show/hide Find Doctors button
        if (result.isAnomalyDetected()) {
            btnFindDoctors.setVisibility(View.VISIBLE);
            btnFindDoctors.setOnClickListener(v -> {
                // Navigate to MedicalFinderFragment (or activity)
                // This is a simple approach: dismiss dialog and optionally use callback
                Toast.makeText(getContext(), "Find doctors feature coming soon", Toast.LENGTH_SHORT).show();
                dismiss();
            });
        } else {
            btnFindDoctors.setVisibility(View.GONE);
        }

        btnClose.setOnClickListener(v -> dismiss());
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null && dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }
}